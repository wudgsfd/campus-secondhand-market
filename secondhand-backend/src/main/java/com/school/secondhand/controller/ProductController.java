package com.school.secondhand.controller;

import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.common.result.Result;
import com.school.secondhand.dto.ProductDTO;
import com.school.secondhand.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 商品模块控制器
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** 公开：分页列表 */
    @GetMapping("/page")
    public Result<PageResult<Map<String, Object>>> page(@RequestParam(required = false) String keyword,
                                                         @RequestParam(required = false) Long categoryId,
                                                         @RequestParam(required = false) Integer condition,
                                                         @RequestParam(required = false) String priceMin,
                                                         @RequestParam(required = false) String priceMax,
                                                         @RequestParam(required = false) String sort,
                                                         @RequestParam(defaultValue = "1") Long pageNum,
                                                         @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(productService.page(keyword, categoryId, condition, priceMin, priceMax, sort, pageNum, pageSize));
    }

    /** 公开：商品详情 */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id));
    }

    /** 发布商品 */
    @PostMapping
    public Result<Void> publish(@Valid @RequestBody ProductDTO dto) {
        productService.publish(dto);
        return Result.ok();
    }

    /** 编辑商品 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        dto.setId(id);
        productService.update(dto);
        return Result.ok();
    }

    /** 卖家下架 */
    @PutMapping("/{id}/off-shelf")
    public Result<Void> offShelf(@PathVariable Long id) {
        productService.offShelf(id);
        return Result.ok();
    }

    /** 删除商品 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.ok();
    }

    /** 我发布的商品 */
    @GetMapping("/my")
    public Result<PageResult<Map<String, Object>>> myProducts(@RequestParam(required = false) Integer status,
                                                              @RequestParam(defaultValue = "1") Long pageNum,
                                                              @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(productService.myProducts(status, pageNum, pageSize));
    }

    /** 某卖家的在售商品 */
    @GetMapping("/seller/{sellerId}")
    public Result<PageResult<Map<String, Object>>> sellerProducts(@PathVariable Long sellerId,
                                                                  @RequestParam(defaultValue = "1") Long pageNum,
                                                                  @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(productService.sellerProducts(sellerId, pageNum, pageSize));
    }

    /** 收藏 / 取消收藏 */
    @PostMapping("/{id}/favorite")
    public Result<Boolean> favorite(@PathVariable Long id) {
        return Result.ok(productService.toggleFavorite(id));
    }

    /** 我的收藏 */
    @GetMapping("/favorite/my")
    public Result<PageResult<Map<String, Object>>> myFavorites(@RequestParam(defaultValue = "1") Long pageNum,
                                                                @RequestParam(defaultValue = "10") Long pageSize) {
        return Result.ok(productService.myFavorites(pageNum, pageSize));
    }
}
