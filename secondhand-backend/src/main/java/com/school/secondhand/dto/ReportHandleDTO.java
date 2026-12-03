package com.school.secondhand.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 处理举报入参 */
public class ReportHandleDTO {

    /** 1 已处理 / 2 已驳回 */
    @NotNull(message = "处理结论不能为空")
    private Integer status;

    @Size(max = 255, message = "处理备注过长")
    private String handleNote;

    /** 已处理时是否联动下架商品 */
    private Boolean offShelfProduct;

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getHandleNote() { return handleNote; }
    public void setHandleNote(String handleNote) { this.handleNote = handleNote; }
    public Boolean getOffShelfProduct() { return offShelfProduct; }
    public void setOffShelfProduct(Boolean offShelfProduct) { this.offShelfProduct = offShelfProduct; }
}
