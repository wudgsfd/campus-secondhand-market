package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.AuditDTO;
import com.school.secondhand.entity.Category;
import com.school.secondhand.entity.Product;
import com.school.secondhand.entity.SysUser;
import com.school.secondhand.entity.TradeOrder;
import com.school.secondhand.mapper.*;
import com.school.secondhand.service.AdminService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final SysUserMapper userMapper;
    private final ProductMapper productMapper;
    private final TradeOrderMapper orderMapper;
    private final CategoryMapper categoryMapper;

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public AdminServiceImpl(SysUserMapper userMapper, ProductMapper productMapper,
                            TradeOrderMapper orderMapper, CategoryMapper categoryMapper) {
        this.userMapper = userMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Map<String, Object> dashboard() {
        Map<String, Object> result = new HashMap<>();

        long userTotal = userMapper.selectCount(null);
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        long newUsers7 = userMapper.selectCount(new QueryWrapper<SysUser>().ge("create_time", sevenDaysAgo));
        long productTotal = productMapper.selectCount(null);
        long onSaleCount = productMapper.selectCount(new QueryWrapper<Product>().eq("status", CommonConstant.PRODUCT_ON_SALE));
        long orderTotal = orderMapper.selectCount(null);

        List<TradeOrder> finishedOrders = orderMapper.selectList(new QueryWrapper<TradeOrder>()
                .eq("status", CommonConstant.ORDER_FINISHED));
        BigDecimal totalAmount = finishedOrders.stream()
                .map(TradeOrder::getPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 近 7 天订单趋势
        List<TradeOrder> recentOrders = orderMapper.selectList(new QueryWrapper<TradeOrder>()
                .ge("create_time", sevenDaysAgo));
        Map<String, Long> orderCountByDay = recentOrders.stream()
                .collect(Collectors.groupingBy(o -> o.getCreateTime().toLocalDate().format(DAY_FORMAT), Collectors.counting()));
        List<Map<String, Object>> orderTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            String key = day.format(DAY_FORMAT);
            Map<String, Object> item = new HashMap<>();
            item.put("date", key);
            item.put("count", orderCountByDay.getOrDefault(key, 0L));
            orderTrend.add(item);
        }

        // 分类商品占比
        List<Product> allProducts = productMapper.selectList(null);
        Map<Long, Long> countByCategory = allProducts.stream()
                .collect(Collectors.groupingBy(Product::getCategoryId, Collectors.counting()));
        Map<Long, String> categoryNames = categoryMapper.selectList(new QueryWrapper<Category>())
                .stream().collect(Collectors.toMap(Category::getId, Category::getName));
        List<Map<String, Object>> categoryRatio = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : countByCategory.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("categoryName", categoryNames.getOrDefault(entry.getKey(), "其他"));
            item.put("count", entry.getValue());
            categoryRatio.add(item);
        }

        // 近 7 天新增用户趋势（与订单趋势同日期轴）
        List<SysUser> recentUsers = userMapper.selectList(new QueryWrapper<SysUser>().ge("create_time", sevenDaysAgo));
        Map<String, Long> userCountByDay = recentUsers.stream()
                .collect(Collectors.groupingBy(u -> u.getCreateTime().toLocalDate().format(DAY_FORMAT), Collectors.counting()));
        List<Map<String, Object>> userTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            String key = day.format(DAY_FORMAT);
            Map<String, Object> item = new HashMap<>();
            item.put("date", key);
            item.put("count", userCountByDay.getOrDefault(key, 0L));
            userTrend.add(item);
        }

        // 商品状态分布（0 待审核 / 1 在售 / 2 已售出 / 3 已下架 / 4 审核驳回）
        Map<Integer, Long> productStatusCount = allProducts.stream()
                .collect(Collectors.groupingBy(Product::getStatus, Collectors.counting()));
        List<Map<String, Object>> productStatusRatio = new ArrayList<>();
        for (int s = 0; s <= 4; s++) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", s);
            item.put("count", productStatusCount.getOrDefault(s, 0L));
            productStatusRatio.add(item);
        }

        // 订单状态分布（0 待付款 / 1 待确认收货 / 2 已完成 / 3 已取消 / 4 已关闭）
        List<TradeOrder> allOrders = orderMapper.selectList(null);
        Map<Integer, Long> orderStatusCount = allOrders.stream()
                .collect(Collectors.groupingBy(TradeOrder::getStatus, Collectors.counting()));
        List<Map<String, Object>> orderStatusRatio = new ArrayList<>();
        for (int s = 0; s <= 4; s++) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", s);
            item.put("count", orderStatusCount.getOrDefault(s, 0L));
            orderStatusRatio.add(item);
        }

        // 浏览量 Top5 热销商品
        List<Product> topList = productMapper.selectPage(new Page<>(1, 5),
                new QueryWrapper<Product>().orderByDesc("view_count")).getRecords();
        List<Map<String, Object>> topProducts = topList.stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getId());
            item.put("title", p.getTitle());
            item.put("price", p.getPrice());
            item.put("viewCount", p.getViewCount());
            item.put("favoriteCount", p.getFavoriteCount());
            item.put("images", StringUtils.hasText(p.getImages()) ? Arrays.asList(p.getImages().split(",")) : Collections.emptyList());
            return item;
        }).collect(Collectors.toList());

        result.put("userTotal", userTotal);
        result.put("newUsers7", newUsers7);
        result.put("productTotal", productTotal);
        result.put("onSaleCount", onSaleCount);
        result.put("orderTotal", orderTotal);
        result.put("totalAmount", totalAmount);
        result.put("orderTrend", orderTrend);
        result.put("userTrend", userTrend);
        result.put("categoryRatio", categoryRatio);
        result.put("productStatusRatio", productStatusRatio);
        result.put("orderStatusRatio", orderStatusRatio);
        result.put("topProducts", topProducts);
        return result;
    }

    @Override
    public PageResult<Map<String, Object>> userPage(String keyword, Integer status, Long pageNum, Long pageSize) {
        QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("username", keyword).or().like("nickname", keyword));
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        Page<SysUser> result = userMapper.selectPage(page, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(u -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("username", u.getUsername());
            map.put("nickname", u.getNickname());
            map.put("avatar", u.getAvatar());
            map.put("phone", u.getPhone());
            map.put("email", u.getEmail());
            map.put("gender", u.getGender());
            map.put("studentNo", u.getStudentNo());
            map.put("college", u.getCollege());
            map.put("intro", u.getIntro());
            map.put("role", u.getRole());
            map.put("status", u.getStatus());
            map.put("lastLoginTime", u.getLastLoginTime());
            map.put("createTime", u.getCreateTime());
            return map;
        }).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void changeUserStatus(Long id, Integer status) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(400, "用户不存在");
        }
        if (CommonConstant.ROLE_ADMIN.equals(user.getRole())) {
            throw new BusinessException(400, "不能操作管理员账号");
        }
        if (!Objects.equals(CommonConstant.USER_STATUS_NORMAL, status) && !Objects.equals(CommonConstant.USER_STATUS_BANNED, status)) {
            throw new BusinessException(400, "状态不合法");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public PageResult<Map<String, Object>> auditProductPage(Integer status, Long pageNum, Long pageSize) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        // 默认查询待审核商品
        wrapper.eq("status", status == null ? CommonConstant.PRODUCT_PENDING : status);
        wrapper.orderByDesc("create_time");
        Page<Product> page = new Page<>(pageNum, pageSize);
        Page<Product> result = productMapper.selectPage(page, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(this::assembleProduct).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void auditProduct(Long id, AuditDTO dto) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(400, "商品不存在");
        }
        // 驳回原因：商品表未设独立字段，记录在操作日志中（假设：如需展示可后续扩展字段）
        product.setStatus(Boolean.TRUE.equals(dto.getPassed())
                ? CommonConstant.PRODUCT_ON_SALE : CommonConstant.PRODUCT_REJECTED);
        productMapper.updateById(product);
    }

    @Override
    public void offShelfProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(400, "商品不存在");
        }
        if (Objects.equals(CommonConstant.PRODUCT_SOLD, product.getStatus())) {
            throw new BusinessException(400, "已售出商品无需下架");
        }
        product.setStatus(CommonConstant.PRODUCT_OFF_SHELF);
        productMapper.updateById(product);
    }

    private Map<String, Object> assembleProduct(Product p) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId());
        map.put("sellerId", p.getSellerId());
        map.put("categoryId", p.getCategoryId());
        map.put("title", p.getTitle());
        map.put("description", p.getDescription());
        map.put("images", StringUtils.hasText(p.getImages()) ? Arrays.asList(p.getImages().split(",")) : Collections.emptyList());
        map.put("price", p.getPrice());
        map.put("originalPrice", p.getOriginalPrice());
        map.put("condition", p.getCondition());
        map.put("location", p.getLocation());
        map.put("status", p.getStatus());
        map.put("viewCount", p.getViewCount());
        map.put("favoriteCount", p.getFavoriteCount());
        map.put("createTime", p.getCreateTime());

        Category category = categoryMapper.selectById(p.getCategoryId());
        map.put("categoryName", category == null ? "其他" : category.getName());
        SysUser seller = userMapper.selectById(p.getSellerId());
        map.put("sellerNickname", seller == null ? "已注销用户" : seller.getNickname());
        map.put("sellerAvatar", seller == null ? null : seller.getAvatar());
        return map;
    }
}
