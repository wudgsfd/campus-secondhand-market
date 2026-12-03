package com.school.secondhand.service;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.CategoryDTO;
import com.school.secondhand.entity.Category;

import java.util.List;

/**
 * 分类模块
 */
public interface CategoryService {

    /** 启用分类列表（前台） */
    List<Category> listEnabled();

    /** 分类分页列表（后台） */
    PageResult<Category> page(Long pageNum, Long pageSize, String keyword, Integer status);

    void create(CategoryDTO dto);

    void update(CategoryDTO dto);

    void delete(Long id);
}
