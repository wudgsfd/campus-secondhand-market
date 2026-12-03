package com.school.secondhand.controller;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.common.result.Result;
import com.school.secondhand.dto.NoticeDTO;
import com.school.secondhand.entity.Notice;
import com.school.secondhand.service.NoticeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告模块控制器
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    /** 前台：已发布公告 */
    @GetMapping("/list")
    public Result<List<Notice>> list() {
        return Result.ok(noticeService.listPublished());
    }

    /** 后台：公告分页 */
    @GetMapping("/page")
    public Result<PageResult<Notice>> page(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(defaultValue = "1") Long pageNum,
                                           @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(noticeService.page(keyword, status, pageNum, pageSize));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody NoticeDTO dto) {
        noticeService.create(dto);
        return Result.ok();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody NoticeDTO dto) {
        noticeService.update(dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.delete(id);
        return Result.ok();
    }
}
