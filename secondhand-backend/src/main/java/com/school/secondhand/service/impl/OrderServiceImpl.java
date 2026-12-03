package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.jwt.UserContext;
import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.OrderCreateDTO;
import com.school.secondhand.entity.Product;
import com.school.secondhand.entity.Review;
import com.school.secondhand.entity.SysUser;
import com.school.secondhand.entity.TradeOrder;
import com.school.secondhand.mapper.ProductMapper;
import com.school.secondhand.mapper.ReviewMapper;
import com.school.secondhand.mapper.SysUserMapper;
import com.school.secondhand.mapper.TradeOrderMapper;
import com.school.secondhand.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final TradeOrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final SysUserMapper userMapper;
    private final ReviewMapper reviewMapper;

    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    public OrderServiceImpl(TradeOrderMapper orderMapper, ProductMapper productMapper, SysUserMapper userMapper, ReviewMapper reviewMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.reviewMapper = reviewMapper;
    }

    @Override
    @Transactional
    public Map<String, Object> create(OrderCreateDTO dto) {
        Long me = UserContext.getUserId();
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null || !Objects.equals(CommonConstant.PRODUCT_ON_SALE, product.getStatus())) {
            throw new BusinessException(400, "商品不存在或已下架");
        }
        if (product.getSellerId().equals(me)) {
            throw new BusinessException(400, "不能购买自己发布的商品");
        }
        // 一件商品同一时刻只允许一笔未完成订单（待付款 / 待确认收货）
        Long active = orderMapper.selectCount(new QueryWrapper<TradeOrder>()
                .eq("product_id", product.getId())
                .in("status", CommonConstant.ORDER_UNPAID, CommonConstant.ORDER_UNCONFIRMED));
        if (active != null && active > 0) {
            throw new BusinessException(400, "该商品已被拍下，请选择其他商品");
        }

        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        order.setBuyerId(me);
        order.setSellerId(product.getSellerId());
        order.setProductId(product.getId());
        order.setPrice(product.getPrice());
        order.setStatus(CommonConstant.ORDER_UNPAID);
        order.setContactName(dto.getContactName());
        order.setContactPhone(dto.getContactPhone());
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);
        return detail(order.getId());
    }

    @Override
    public PageResult<Map<String, Object>> myBuy(Integer status, Long pageNum, Long pageSize) {
        Long me = UserContext.getUserId();
        QueryWrapper<TradeOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("buyer_id", me);
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        return pageOrders(wrapper, pageNum, pageSize);
    }

    @Override
    public PageResult<Map<String, Object>> mySell(Integer status, Long pageNum, Long pageSize) {
        Long me = UserContext.getUserId();
        QueryWrapper<TradeOrder> wrapper = new QueryWrapper<>();
        wrapper.eq("seller_id", me);
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        return pageOrders(wrapper, pageNum, pageSize);
    }

    @Override
    public Map<String, Object> detail(Long id) {
        TradeOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(400, "订单不存在");
        }
        Long me = UserContext.getUserId();
        if (!order.getBuyerId().equals(me) && !order.getSellerId().equals(me)) {
            throw new BusinessException(403, "无权查看该订单");
        }
        return assemble(order);
    }

    @Override
    public void pay(Long id) {
        TradeOrder order = requireBuyer(id);
        if (!Objects.equals(CommonConstant.ORDER_UNPAID, order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不允许付款");
        }
        order.setStatus(CommonConstant.ORDER_UNCONFIRMED);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void confirm(Long id) {
        TradeOrder order = requireBuyer(id);
        if (!Objects.equals(CommonConstant.ORDER_UNCONFIRMED, order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不允许确认收货");
        }
        order.setStatus(CommonConstant.ORDER_FINISHED);
        order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);
        // 商品置为已售出
        Product product = productMapper.selectById(order.getProductId());
        if (product != null) {
            product.setStatus(CommonConstant.PRODUCT_SOLD);
            productMapper.updateById(product);
        }
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        TradeOrder order = requireBuyer(id);
        if (!Arrays.asList(CommonConstant.ORDER_UNPAID, CommonConstant.ORDER_UNCONFIRMED).contains(order.getStatus())) {
            throw new BusinessException(400, "订单已结束，无法取消");
        }
        order.setStatus(CommonConstant.ORDER_CANCELED);
        order.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 若商品没有其他未完成订单，且未被售出，恢复在售
        Long active = orderMapper.selectCount(new QueryWrapper<TradeOrder>()
                .eq("product_id", order.getProductId())
                .ne("id", order.getId())
                .in("status", CommonConstant.ORDER_UNPAID, CommonConstant.ORDER_UNCONFIRMED));
        Product product = productMapper.selectById(order.getProductId());
        if (product != null && (active == null || active == 0)
                && !Objects.equals(CommonConstant.PRODUCT_SOLD, product.getStatus())) {
            product.setStatus(CommonConstant.PRODUCT_ON_SALE);
            productMapper.updateById(product);
        }
    }

    // --------------------------------------------------------------------- 私有辅助

    private TradeOrder requireBuyer(Long id) {
        TradeOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(400, "订单不存在");
        }
        Long me = UserContext.getUserId();
        if (!order.getBuyerId().equals(me)) {
            throw new BusinessException(403, "无权操作该订单");
        }
        return order;
    }

    private PageResult<Map<String, Object>> pageOrders(QueryWrapper<TradeOrder> wrapper, Long pageNum, Long pageSize) {
        Page<TradeOrder> page = new Page<>(pageNum, pageSize);
        Page<TradeOrder> result = orderMapper.selectPage(page, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream()
                .map(this::assemble).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    private Map<String, Object> assemble(TradeOrder order) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", order.getId());
        map.put("orderNo", order.getOrderNo());
        map.put("buyerId", order.getBuyerId());
        map.put("sellerId", order.getSellerId());
        map.put("productId", order.getProductId());
        map.put("price", order.getPrice());
        map.put("status", order.getStatus());
        map.put("contactName", order.getContactName());
        map.put("contactPhone", order.getContactPhone());
        map.put("remark", order.getRemark());
        map.put("payTime", order.getPayTime());
        map.put("finishTime", order.getFinishTime());
        map.put("cancelTime", order.getCancelTime());
        map.put("createTime", order.getCreateTime());

        Product product = productMapper.selectById(order.getProductId());
        if (product != null) {
            map.put("productTitle", product.getTitle());
            String images = product.getImages();
            map.put("productImage", images == null || images.isBlank() ? null : images.split(",")[0]);
            map.put("productCondition", product.getCondition());
            map.put("productStatus", product.getStatus());
        }
        SysUser buyer = userMapper.selectById(order.getBuyerId());
        SysUser seller = userMapper.selectById(order.getSellerId());
        map.put("buyerNickname", buyer == null ? "已注销用户" : buyer.getNickname());
        map.put("sellerNickname", seller == null ? "已注销用户" : seller.getNickname());
        map.put("sellerAvatar", seller == null ? null : seller.getAvatar());

        Long me = UserContext.getUserId();
        Long reviewedCnt = reviewMapper.selectCount(new QueryWrapper<Review>()
                .eq("order_id", order.getId()).eq("reviewer_id", me));
        map.put("reviewed", reviewedCnt != null && reviewedCnt > 0);
        return map;
    }

    private String generateOrderNo() {
        Random random = new Random();
        int rand = random.nextInt(900) + 100;
        return "SH" + LocalDateTime.now().format(ORDER_NO_FORMAT) + rand;
    }
}
