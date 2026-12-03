package com.school.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 私信入参 */
public class PrivateMessageDTO {

    @NotNull(message = "接收人不能为空")
    private Long toId;

    @NotBlank(message = "私信内容不能为空")
    @Size(max = 500, message = "私信过长")
    private String content;

    public Long getToId() { return toId; }
    public void setToId(Long toId) { this.toId = toId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
