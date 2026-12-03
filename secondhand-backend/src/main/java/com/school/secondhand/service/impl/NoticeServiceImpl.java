package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.jwt.UserContext;
import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.NoticeDTO;
import com.school.secondhand.entity.Notice;
import com.school.secondhand.mapper.NoticeMapper;
import com.school.secondhand.service.NoticeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    private final NoticeMapper noticeMapper;

    public NoticeServiceImpl(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    @Override
    public List<Notice> listPublished() {
        return noticeMapper.selectList(new QueryWrapper<Notice>()
                .eq("status", CommonConstant.STATUS_ENABLED)
                .orderByDesc("create_time"));
    }

    @Override
    public PageResult<Notice> page(String keyword, Integer status, Long pageNum, Long pageSize) {
        QueryWrapper<Notice> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like("title", keyword);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Notice> page = new Page<>(pageNum, pageSize);
        Page<Notice> result = noticeMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void create(NoticeDTO dto) {
        Notice notice = new Notice();
        notice.setTitle(dto.getTitle());
        notice.setContent(dto.getContent());
        notice.setStatus(dto.getStatus() == null ? CommonConstant.STATUS_ENABLED : dto.getStatus());
        notice.setPublisherId(UserContext.getUserId());
        noticeMapper.insert(notice);
    }

    @Override
    public void update(NoticeDTO dto) {
        Notice exist = noticeMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException(400, "公告不存在");
        }
        exist.setTitle(dto.getTitle());
        exist.setContent(dto.getContent());
        if (dto.getStatus() != null) {
            exist.setStatus(dto.getStatus());
        }
        noticeMapper.updateById(exist);
    }

    @Override
    public void delete(Long id) {
        noticeMapper.deleteById(id);
    }
}
