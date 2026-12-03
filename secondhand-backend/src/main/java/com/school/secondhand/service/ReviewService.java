package com.school.secondhand.service;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.ReviewDTO;

import java.util.Map;

/**
 * 评价模块
 */
public interface ReviewService {

    /** 对已完成订单评价 */
    void submit(ReviewDTO dto);

    /** 某用户收到的评价列表 */
    PageResult<Map<String, Object>> userReviews(Long userId, Long pageNum, Long pageSize);
}
