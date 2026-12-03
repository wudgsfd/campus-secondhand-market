package com.school.secondhand.service;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.ProductDTO;

import java.util.Map;

/**
 * 商品模块
 */
public interface ProductService {

    /** 公开分页列表：keyword、categoryId、condition、priceMin、priceMax、sort、pageNum、pageSize */
    PageResult<Map<String, Object>> page(String keyword, Long categoryId, Integer condition,
                                         String priceMin, String priceMax, String sort,
                                         Long pageNum, Long pageSize);

    /** 商品详情（浏览量 +1，含卖家信息、留言列表） */
    Map<String, Object> detail(Long id);

    /** 发布商品（提交后待审核） */
    void publish(ProductDTO dto);

    /** 编辑自己的商品 */
    void update(ProductDTO dto);

    /** 卖家主动下架 */
    void offShelf(Long id);

    /** 删除自己未成交的商品 */
    void delete(Long id);

    /** 我发布的商品（可按状态筛选） */
    PageResult<Map<String, Object>> myProducts(Integer status, Long pageNum, Long pageSize);

    /** 某卖家的在售商品 */
    PageResult<Map<String, Object>> sellerProducts(Long sellerId, Long pageNum, Long pageSize);

    /** 收藏 / 取消收藏 toggle，返回当前是否已收藏 */
    boolean toggleFavorite(Long productId);

    /** 我的收藏列表 */
    PageResult<Map<String, Object>> myFavorites(Long pageNum, Long pageSize);
}
