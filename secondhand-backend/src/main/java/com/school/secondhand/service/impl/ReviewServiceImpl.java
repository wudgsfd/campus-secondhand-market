package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.jwt.UserContext;
import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.ReviewDTO;
import com.school.secondhand.entity.Review;
import com.school.secondhand.entity.SysUser;
import com.school.secondhand.entity.TradeOrder;
import com.school.secondhand.mapper.ReviewMapper;
import com.school.secondhand.mapper.SysUserMapper;
import com.school.secondhand.mapper.TradeOrderMapper;
import com.school.secondhand.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewMapper reviewMapper;
    private final TradeOrderMapper orderMapper;
    private final SysUserMapper userMapper;

    public ReviewServiceImpl(ReviewMapper reviewMapper, TradeOrderMapper orderMapper, SysUserMapper userMapper) {
        this.reviewMapper = reviewMapper;
        this.orderMapper = orderMapper;
        this.userMapper = userMapper;
    }

    @Override
    public void submit(ReviewDTO dto) {
        TradeOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException(400, "订单不存在");
        }
        if (!Objects.equals(CommonConstant.ORDER_FINISHED, order.getStatus())) {
            throw new BusinessException(400, "订单完成后才可评价");
        }
        Long me = UserContext.getUserId();
        boolean isBuyer = order.getBuyerId().equals(me);
        boolean isSeller = order.getSellerId().equals(me);
        if (!isBuyer && !isSeller) {
            throw new BusinessException(403, "无权评价该订单");
        }
        Long repeated = reviewMapper.selectCount(new QueryWrapper<Review>()
                .eq("order_id", order.getId()).eq("reviewer_id", me));
        if (repeated != null && repeated > 0) {
            throw new BusinessException(400, "您已评价过该订单");
        }

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setReviewerId(me);
        review.setRevieweeId(isBuyer ? order.getSellerId() : order.getBuyerId());
        review.setScore(dto.getScore());
        review.setContent(dto.getContent());
        reviewMapper.insert(review);
    }

    @Override
    public PageResult<Map<String, Object>> userReviews(Long userId, Long pageNum, Long pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);
        Page<Review> result = reviewMapper.selectPage(page, new QueryWrapper<Review>()
                .eq("reviewee_id", userId).orderByDesc("create_time"));
        List<Map<String, Object>> records = result.getRecords().stream().map(r -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("orderId", r.getOrderId());
            map.put("score", r.getScore());
            map.put("content", r.getContent());
            map.put("createTime", r.getCreateTime());
            map.put("reviewerId", r.getReviewerId());
            SysUser reviewer = userMapper.selectById(r.getReviewerId());
            map.put("reviewerNickname", reviewer == null ? "已注销用户" : reviewer.getNickname());
            map.put("reviewerAvatar", reviewer == null ? null : reviewer.getAvatar());
            return map;
        }).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }
}
