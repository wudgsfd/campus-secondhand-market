package com.school.secondhand.service;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.NoticeDTO;
import com.school.secondhand.entity.Notice;

import java.util.List;

/**
 * 公告模块
 */
public interface NoticeService {

    /** 已发布公告列表（前台） */
    List<Notice> listPublished();

    /** 公告分页（后台） */
    PageResult<Notice> page(String keyword, Integer status, Long pageNum, Long pageSize);

    void create(NoticeDTO dto);

    void update(NoticeDTO dto);

    void delete(Long id);
}
