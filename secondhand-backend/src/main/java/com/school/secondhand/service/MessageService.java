package com.school.secondhand.service;

import com.school.secondhand.dto.PrivateMessageDTO;
import com.school.secondhand.dto.ProductMessageDTO;

import java.util.List;
import java.util.Map;

/**
 * 留言与私信模块
 */
public interface MessageService {

    /** 商品留言列表 */
    List<Map<String, Object>> productMessages(Long productId);

    /** 发表商品留言 */
    void postProductMessage(ProductMessageDTO dto);

    /** 我的私信会话列表（聚合最后一条、对方信息、未读数） */
    List<Map<String, Object>> privateSessions();

    /** 与某用户的私信记录（自动标记已读） */
    List<Map<String, Object>> privateMessages(Long userId);

    /** 发送私信 */
    void sendPrivate(PrivateMessageDTO dto);
}
