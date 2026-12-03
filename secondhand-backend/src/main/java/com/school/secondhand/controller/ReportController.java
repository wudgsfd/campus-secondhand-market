package com.school.secondhand.controller;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.common.result.Result;
import com.school.secondhand.dto.ReportDTO;
import com.school.secondhand.dto.ReportHandleDTO;
import com.school.secondhand.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 举报模块控制器
 */
@RestController
@RequestMapping("/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /** 提交举报 */
    @PostMapping
    public Result<Void> submit(@Valid @RequestBody ReportDTO dto) {
        reportService.submit(dto);
        return Result.ok();
    }

    /** 后台：举报分页 */
    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(@RequestParam(required = false) Integer status,
                                                        @RequestParam(defaultValue = "1") Long pageNum,
                                                        @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(reportService.page(status, pageNum, pageSize));
    }

    /** 后台：处理举报 */
    @PutMapping("/{id}/handle")
    public Result<Void> handle(@PathVariable Long id, @Valid @RequestBody ReportHandleDTO dto) {
        reportService.handle(id, dto);
        return Result.ok();
    }
}
