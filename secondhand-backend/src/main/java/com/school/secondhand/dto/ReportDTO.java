package com.school.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 提交举报入参 */
public class ReportDTO {

    @NotNull(message = "商品不能为空")
    private Long productId;

    @NotBlank(message = "请选择举报理由")
    @Size(max = 100, message = "理由过长")
    private String reason;

    @Size(max = 500, message = "补充说明过长")
    private String description;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
