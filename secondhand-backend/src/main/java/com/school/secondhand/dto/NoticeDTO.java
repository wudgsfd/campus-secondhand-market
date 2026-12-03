package com.school.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 公告新增/编辑入参 */
public class NoticeDTO {

    private Long id;

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 100, message = "标题过长")
    private String title;

    @NotBlank(message = "公告正文不能为空")
    private String content;

    /** 1 发布 / 0 下架 */
    private Integer status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
