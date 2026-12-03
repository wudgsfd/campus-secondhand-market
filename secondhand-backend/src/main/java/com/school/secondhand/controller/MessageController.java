package com.school.secondhand.controller;

import com.school.secondhand.common.result.Result;
import com.school.secondhand.dto.PrivateMessageDTO;
import com.school.secondhand.dto.ProductMessageDTO;
import com.school.secondhand.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 留言与私信模块控制器
 */
@RestController
@RequestMapping("/message")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /** 商品留言列表（公开） */
    @GetMapping("/product/{productId}")
    public Result<List<Map<String, Object>>> productMessages(@PathVariable Long productId) {
        return Result.ok(messageService.productMessages(productId));
    }

    /** 发表商品留言 */
    @PostMapping("/product")
    public Result<Void> postProductMessage(@Valid @RequestBody ProductMessageDTO dto) {
        messageService.postProductMessage(dto);
        return Result.ok();
    }

    /** 我的私信会话列表 */
    @GetMapping("/private/sessions")
    public Result<List<Map<String, Object>>> privateSessions() {
        return Result.ok(messageService.privateSessions());
    }

    /** 与某用户的私信记录 */
    @GetMapping("/private/{userId}")
    public Result<List<Map<String, Object>>> privateMessages(@PathVariable Long userId) {
        return Result.ok(messageService.privateMessages(userId));
    }

    /** 发送私信 */
    @PostMapping("/private")
    public Result<Void> sendPrivate(@Valid @RequestBody PrivateMessageDTO dto) {
        messageService.sendPrivate(dto);
        return Result.ok();
    }
}
