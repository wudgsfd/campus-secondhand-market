package com.school.secondhand.service;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.ReportDTO;
import com.school.secondhand.dto.ReportHandleDTO;

import java.util.Map;

/**
 * 举报模块
 */
public interface ReportService {

    /** 提交举报 */
    void submit(ReportDTO dto);

    /** 举报分页列表（后台） */
    PageResult<Map<String, Object>> page(Integer status, Long pageNum, Long pageSize);

    /** 处理举报 */
    void handle(Long id, ReportHandleDTO dto);
}
