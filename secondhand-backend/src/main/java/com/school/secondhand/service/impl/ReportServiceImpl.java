package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.jwt.UserContext;
import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.ReportDTO;
import com.school.secondhand.dto.ReportHandleDTO;
import com.school.secondhand.entity.Product;
import com.school.secondhand.entity.Report;
import com.school.secondhand.entity.SysUser;
import com.school.secondhand.mapper.ProductMapper;
import com.school.secondhand.mapper.ReportMapper;
import com.school.secondhand.mapper.SysUserMapper;
import com.school.secondhand.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;
    private final ProductMapper productMapper;
    private final SysUserMapper userMapper;

    public ReportServiceImpl(ReportMapper reportMapper, ProductMapper productMapper, SysUserMapper userMapper) {
        this.reportMapper = reportMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    @Override
    public void submit(ReportDTO dto) {
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(400, "被举报商品不存在");
        }
        Report report = new Report();
        report.setReporterId(UserContext.getUserId());
        report.setProductId(dto.getProductId());
        report.setReason(dto.getReason());
        report.setDescription(dto.getDescription());
        report.setStatus(CommonConstant.REPORT_PENDING);
        reportMapper.insert(report);
    }

    @Override
    public PageResult<Map<String, Object>> page(Integer status, Long pageNum, Long pageSize) {
        QueryWrapper<Report> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Report> page = new Page<>(pageNum, pageSize);
        Page<Report> result = reportMapper.selectPage(page, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream().map(this::assemble).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public void handle(Long id, ReportHandleDTO dto) {
        Report report = reportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException(400, "举报记录不存在");
        }
        if (!Objects.equals(CommonConstant.REPORT_HANDLED, dto.getStatus()) && !Objects.equals(CommonConstant.REPORT_REJECTED, dto.getStatus())) {
            throw new BusinessException(400, "处理结论不合法");
        }
        report.setStatus(dto.getStatus());
        report.setHandleNote(dto.getHandleNote());
        report.setAdminId(UserContext.getUserId());
        report.setHandleTime(LocalDateTime.now());
        reportMapper.updateById(report);

        // 已处理且勾选联动下架时，强制下架商品
        if (Objects.equals(CommonConstant.REPORT_HANDLED, dto.getStatus()) && Boolean.TRUE.equals(dto.getOffShelfProduct())) {
            Product product = productMapper.selectById(report.getProductId());
            if (product != null && !Objects.equals(CommonConstant.PRODUCT_SOLD, product.getStatus())) {
                product.setStatus(CommonConstant.PRODUCT_OFF_SHELF);
                productMapper.updateById(product);
            }
        }
    }

    private Map<String, Object> assemble(Report r) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", r.getId());
        map.put("reporterId", r.getReporterId());
        map.put("productId", r.getProductId());
        map.put("reason", r.getReason());
        map.put("description", r.getDescription());
        map.put("status", r.getStatus());
        map.put("handleNote", r.getHandleNote());
        map.put("adminId", r.getAdminId());
        map.put("handleTime", r.getHandleTime());
        map.put("createTime", r.getCreateTime());

        SysUser reporter = userMapper.selectById(r.getReporterId());
        map.put("reporterNickname", reporter == null ? "已注销用户" : reporter.getNickname());
        Product product = productMapper.selectById(r.getProductId());
        map.put("productTitle", product == null ? "商品已删除" : product.getTitle());
        map.put("productStatus", product == null ? null : product.getStatus());
        return map;
    }
}
