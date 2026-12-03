package com.school.secondhand.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 商品审核入参 */
public class AuditDTO {

    /** true 通过 / false 驳回 */
    @NotNull(message = "审核结论不能为空")
    private Boolean passed;

    @Size(max = 255, message = "驳回原因过长")
    private String reason;

    public Boolean getPassed() { return passed; }
    public void setPassed(Boolean passed) { this.passed = passed; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
