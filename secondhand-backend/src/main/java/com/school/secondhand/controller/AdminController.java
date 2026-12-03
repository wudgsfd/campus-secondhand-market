package com.school.secondhand.controller;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.common.result.Result;
import com.school.secondhand.dto.AuditDTO;
import com.school.secondhand.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 后台管理模块控制器（需 ADMIN 角色）
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** 仪表盘统计 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(adminService.dashboard());
    }

    /** 用户分页 */
    @GetMapping("/user/page")
    public Result<PageResult<Map<String, Object>>> userPage(@RequestParam(required = false) String keyword,
                                                            @RequestParam(required = false) Integer status,
                                                            @RequestParam(defaultValue = "1") Long pageNum,
                                                            @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(adminService.userPage(keyword, status, pageNum, pageSize));
    }

    /** 封禁 / 解封用户 */
    @PutMapping("/user/{id}/status")
    public Result<Void> changeUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        adminService.changeUserStatus(id, body.get("status"));
        return Result.ok();
    }

    /** 商品审核分页 */
    @GetMapping("/product/audit/page")
    public Result<PageResult<Map<String, Object>>> auditProductPage(@RequestParam(required = false) Integer status,
                                                                    @RequestParam(defaultValue = "1") Long pageNum,
                                                                    @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(adminService.auditProductPage(status, pageNum, pageSize));
    }

    /** 审核通过 / 驳回 */
    @PutMapping("/product/{id}/audit")
    public Result<Void> auditProduct(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        adminService.auditProduct(id, dto);
        return Result.ok();
    }

    /** 强制下架违规商品 */
    @PutMapping("/product/{id}/off-shelf")
    public Result<Void> offShelfProduct(@PathVariable Long id) {
        adminService.offShelfProduct(id);
        return Result.ok();
    }
}
