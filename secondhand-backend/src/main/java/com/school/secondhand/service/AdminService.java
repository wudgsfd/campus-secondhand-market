package com.school.secondhand.service;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.AuditDTO;

import java.util.Map;

/**
 * 后台管理模块
 */
public interface AdminService {

    /** 仪表盘统计 */
    Map<String, Object> dashboard();

    /** 用户分页 */
    PageResult<Map<String, Object>> userPage(String keyword, Integer status, Long pageNum, Long pageSize);

    /** 封禁 / 解封用户 */
    void changeUserStatus(Long id, Integer status);

    /** 商品审核分页（默认待审核） */
    PageResult<Map<String, Object>> auditProductPage(Integer status, Long pageNum, Long pageSize);

    /** 审核通过 / 驳回 */
    void auditProduct(Long id, AuditDTO dto);

    /** 强制下架违规商品 */
    void offShelfProduct(Long id);
}
