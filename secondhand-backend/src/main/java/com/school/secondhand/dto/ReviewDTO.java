package com.school.secondhand.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 评价入参 */
public class ReviewDTO {

    @NotNull(message = "订单不能为空")
    private Long orderId;

    @NotNull(message = "请打分")
    @Min(value = 1, message = "评分 1~5 星")
    @Max(value = 5, message = "评分 1~5 星")
    private Integer score;

    @Size(max = 500, message = "评价过长")
    private String content;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
