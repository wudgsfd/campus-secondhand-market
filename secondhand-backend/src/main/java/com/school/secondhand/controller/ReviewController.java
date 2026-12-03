package com.school.secondhand.controller;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.common.result.Result;
import com.school.secondhand.dto.ReviewDTO;
import com.school.secondhand.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 评价模块控制器
 */
@RestController
@RequestMapping("/review")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public Result<Void> submit(@Valid @RequestBody ReviewDTO dto) {
        reviewService.submit(dto);
        return Result.ok();
    }

    /** 某用户收到的评价（公开） */
    @GetMapping("/user/{userId}")
    public Result<PageResult<Map<String, Object>>> userReviews(@PathVariable Long userId,
                                                               @RequestParam(defaultValue = "1") Long pageNum,
                                                               @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(reviewService.userReviews(userId, pageNum, pageSize));
    }
}
