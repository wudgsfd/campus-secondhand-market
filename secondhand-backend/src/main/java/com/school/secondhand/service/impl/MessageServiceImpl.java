package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.jwt.UserContext;
import com.school.secondhand.dto.PrivateMessageDTO;
import com.school.secondhand.dto.ProductMessageDTO;
import com.school.secondhand.entity.PrivateMessage;
import com.school.secondhand.entity.Product;
import com.school.secondhand.entity.ProductMessage;
import com.school.secondhand.entity.SysUser;
import com.school.secondhand.mapper.PrivateMessageMapper;
import com.school.secondhand.mapper.ProductMapper;
import com.school.secondhand.mapper.ProductMessageMapper;
import com.school.secondhand.mapper.SysUserMapper;
import com.school.secondhand.service.MessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    private final PrivateMessageMapper privateMessageMapper;
    private final ProductMessageMapper productMessageMapper;
    private final ProductMapper productMapper;
    private final SysUserMapper userMapper;

    public MessageServiceImpl(PrivateMessageMapper privateMessageMapper,
                              ProductMessageMapper productMessageMapper,
                              ProductMapper productMapper,
                              SysUserMapper userMapper) {
        this.privateMessageMapper = privateMessageMapper;
        this.productMessageMapper = productMessageMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<Map<String, Object>> productMessages(Long productId) {
        List<ProductMessage> messages = productMessageMapper.selectList(new QueryWrapper<ProductMessage>()
                .eq("product_id", productId)
                .eq("status", 1)
                .orderByDesc("create_time"));
        return messages.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("content", m.getContent());
            map.put("createTime", m.getCreateTime());
            map.put("userId", m.getUserId());
            SysUser sender = userMapper.selectById(m.getUserId());
            map.put("nickname", sender == null ? "已注销用户" : sender.getNickname());
            map.put("avatar", sender == null ? null : sender.getAvatar());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public void postProductMessage(ProductMessageDTO dto) {
        Long userId = UserContext.getUserId();
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(400, "商品不存在");
        }
        ProductMessage message = new ProductMessage();
        message.setProductId(dto.getProductId());
        message.setUserId(userId);
        message.setContent(dto.getContent());
        message.setStatus(1);
        productMessageMapper.insert(message);
    }

    @Override
    public List<Map<String, Object>> privateSessions() {
        Long me = UserContext.getUserId();
        List<PrivateMessage> all = privateMessageMapper.selectList(new QueryWrapper<PrivateMessage>()
                .and(w -> w.eq("from_id", me).or().eq("to_id", me))
                .orderByDesc("create_time"));

        Map<Long, List<PrivateMessage>> byPeer = new HashMap<>();
        for (PrivateMessage m : all) {
            Long peer = m.getFromId().equals(me) ? m.getToId() : m.getFromId();
            byPeer.computeIfAbsent(peer, k -> new ArrayList<>()).add(m);
        }

        List<Map<String, Object>> sessions = new ArrayList<>();
        for (Map.Entry<Long, List<PrivateMessage>> entry : byPeer.entrySet()) {
            Long peerId = entry.getKey();
            List<PrivateMessage> list = entry.getValue();
            PrivateMessage last = list.get(0);
            long unread = list.stream().filter(m -> m.getToId().equals(me) && m.getIsRead() == 0).count();
            SysUser peer = userMapper.selectById(peerId);

            Map<String, Object> map = new HashMap<>();
            map.put("peerId", peerId);
            map.put("peerNickname", peer == null ? "已注销用户" : peer.getNickname());
            map.put("peerAvatar", peer == null ? null : peer.getAvatar());
            map.put("lastContent", last.getContent());
            map.put("lastTime", last.getCreateTime());
            map.put("unreadCount", unread);
            map.put("isFromMe", last.getFromId().equals(me));
            sessions.add(map);
        }
        // 按最后消息时间倒序
        sessions.sort((a, b) -> ((LocalDateTime) b.get("lastTime")).compareTo((LocalDateTime) a.get("lastTime")));
        return sessions;
    }

    @Override
    public List<Map<String, Object>> privateMessages(Long userId) {
        Long me = UserContext.getUserId();
        List<PrivateMessage> records = privateMessageMapper.selectList(new QueryWrapper<PrivateMessage>()
                .and(w -> w.eq("from_id", me).eq("to_id", userId))
                .or(w -> w.eq("from_id", userId).eq("to_id", me))
                .orderByAsc("create_time"));

        // 将对方发给我的消息标记为已读
        List<PrivateMessage> unread = records.stream()
                .filter(m -> m.getToId().equals(me) && m.getIsRead() == 0)
                .collect(Collectors.toList());
        for (PrivateMessage m : unread) {
            m.setIsRead(1);
            privateMessageMapper.updateById(m);
        }

        return records.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("fromId", m.getFromId());
            map.put("toId", m.getToId());
            map.put("content", m.getContent());
            map.put("isRead", m.getIsRead());
            map.put("createTime", m.getCreateTime());
            map.put("isFromMe", m.getFromId().equals(me));
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public void sendPrivate(PrivateMessageDTO dto) {
        Long me = UserContext.getUserId();
        if (dto.getToId().equals(me)) {
            throw new BusinessException(400, "不能给自己发私信");
        }
        SysUser to = userMapper.selectById(dto.getToId());
        if (to == null) {
            throw new BusinessException(400, "接收用户不存在");
        }
        PrivateMessage message = new PrivateMessage();
        message.setFromId(me);
        message.setToId(dto.getToId());
        message.setContent(dto.getContent());
        message.setIsRead(0);
        privateMessageMapper.insert(message);
    }
}
