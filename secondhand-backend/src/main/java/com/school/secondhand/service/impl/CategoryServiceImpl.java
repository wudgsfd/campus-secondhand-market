package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.CategoryDTO;
import com.school.secondhand.entity.Category;
import com.school.secondhand.entity.Product;
import com.school.secondhand.mapper.CategoryMapper;
import com.school.secondhand.mapper.ProductMapper;
import com.school.secondhand.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper, ProductMapper productMapper) {
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
    }

    @Override
    public List<Category> listEnabled() {
        return categoryMapper.selectList(new QueryWrapper<Category>()
                .eq("status", CommonConstant.STATUS_ENABLED)
                .orderByAsc("sort")
                .orderByAsc("id"));
    }

    @Override
    public PageResult<Category> page(Long pageNum, Long pageSize, String keyword, Integer status) {
        Page<Category> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like("name", keyword);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByAsc("sort").orderByAsc("id");
        Page<Category> result = categoryMapper.selectPage(page, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public void create(CategoryDTO dto) {
        Category category = new Category();
        category.setName(dto.getName());
        category.setIcon(dto.getIcon());
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        category.setStatus(dto.getStatus() == null ? CommonConstant.STATUS_ENABLED : dto.getStatus());
        categoryMapper.insert(category);
    }

    @Override
    public void update(CategoryDTO dto) {
        Category exist = categoryMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BusinessException(400, "分类不存在");
        }
        exist.setName(dto.getName());
        exist.setIcon(dto.getIcon());
        if (dto.getSort() != null) {
            exist.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            exist.setStatus(dto.getStatus());
        }
        categoryMapper.updateById(exist);
    }

    @Override
    public void delete(Long id) {
        Long refCount = productMapper.selectCount(new QueryWrapper<Product>().eq("category_id", id));
        if (refCount != null && refCount > 0) {
            throw new BusinessException(400, "该分类下仍有商品，无法删除");
        }
        categoryMapper.deleteById(id);
    }
}
