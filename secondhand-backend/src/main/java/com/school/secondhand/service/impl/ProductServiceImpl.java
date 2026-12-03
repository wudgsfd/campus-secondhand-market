package com.school.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.school.secondhand.common.constant.CommonConstant;
import com.school.secondhand.common.exception.BusinessException;
import com.school.secondhand.common.jwt.UserContext;
import com.school.secondhand.common.result.PageResult;
import com.school.secondhand.dto.ProductDTO;
import com.school.secondhand.entity.*;
import com.school.secondhand.mapper.*;
import com.school.secondhand.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final SysUserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final ProductMessageMapper messageMapper;

    public ProductServiceImpl(ProductMapper productMapper, SysUserMapper userMapper,
                              CategoryMapper categoryMapper, FavoriteMapper favoriteMapper,
                              ProductMessageMapper messageMapper) {
        this.productMapper = productMapper;
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.favoriteMapper = favoriteMapper;
        this.messageMapper = messageMapper;
    }

    @Override
    public PageResult<Map<String, Object>> page(String keyword, Long categoryId, Integer condition,
                                                String priceMin, String priceMax, String sort,
                                                Long pageNum, Long pageSize) {
        QueryWrapper<Product> wrapper = buildPublicWrapper(keyword, categoryId, condition, priceMin, priceMax);
        applySort(wrapper, sort);
        Page<Product> page = new Page<>(pageNum, pageSize);
        Page<Product> result = productMapper.selectPage(page, wrapper);
        List<Map<String, Object>> cards = result.getRecords().stream()
                .map(p -> toCard(p, false))
                .collect(Collectors.toList());
        return PageResult.of(cards, result.getTotal(), result.getCurrent(), result.getSize());
    }

    private QueryWrapper<Product> buildPublicWrapper(String keyword, Long categoryId, Integer condition,
                                                     String priceMin, String priceMax) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("status", CommonConstant.PRODUCT_ON_SALE);
        if (StringUtils.hasText(keyword)) {
            wrapper.like("title", keyword);
        }
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        if (condition != null) {
            wrapper.eq("condition", condition);
        }
        if (StringUtils.hasText(priceMin)) {
            wrapper.ge("price", new BigDecimal(priceMin));
        }
        if (StringUtils.hasText(priceMax)) {
            wrapper.le("price", new BigDecimal(priceMax));
        }
        return wrapper;
    }

    private void applySort(QueryWrapper<Product> wrapper, String sort) {
        if ("price_asc".equals(sort)) {
            wrapper.orderByAsc("price");
        } else if ("price_desc".equals(sort)) {
            wrapper.orderByDesc("price");
        } else {
            wrapper.orderByDesc("create_time");
        }
    }

    @Override
    public Map<String, Object> detail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(400, "商品不存在或已下架");
        }
        // 浏览量 +1
        product.setViewCount((product.getViewCount() == null ? 0 : product.getViewCount()) + 1);
        productMapper.updateById(product);

        Map<String, Object> detail = toCard(product, currentFavorited(id));

        // 留言列表（公开可见，按时间倒序，带留言人信息）
        List<ProductMessage> messages = messageMapper.selectList(new QueryWrapper<ProductMessage>()
                .eq("product_id", id)
                .eq("status", CommonConstant.STATUS_ENABLED)
                .orderByDesc("create_time"));
        List<Map<String, Object>> messageList = messages.stream().map(m -> {
            Map<String, Object> mm = new HashMap<>();
            mm.put("id", m.getId());
            mm.put("content", m.getContent());
            mm.put("createTime", m.getCreateTime());
            SysUser sender = userMapper.selectById(m.getUserId());
            mm.put("userId", m.getUserId());
            mm.put("nickname", sender == null ? "已注销用户" : sender.getNickname());
            mm.put("avatar", sender == null ? null : sender.getAvatar());
            return mm;
        }).collect(Collectors.toList());
        detail.put("messages", messageList);
        return detail;
    }

    @Override
    public void publish(ProductDTO dto) {
        Long userId = UserContext.getUserId();
        Product product = new Product();
        product.setSellerId(userId);
        fillProduct(product, dto);
        product.setStatus(CommonConstant.PRODUCT_PENDING);
        product.setViewCount(0);
        product.setFavoriteCount(0);
        productMapper.insert(product);
    }

    @Override
    public void update(ProductDTO dto) {
        Product product = requireOwnProduct(dto.getId());
        if (CommonConstant.PRODUCT_SOLD == product.getStatus()) {
            throw new BusinessException(400, "已售出商品不可编辑");
        }
        fillProduct(product, dto);
        // 驳回后修改重新进入待审核
        if (CommonConstant.PRODUCT_REJECTED == product.getStatus()) {
            product.setStatus(CommonConstant.PRODUCT_PENDING);
        }
        productMapper.updateById(product);
    }

    @Override
    public void offShelf(Long id) {
        Product product = requireOwnProduct(id);
        if (CommonConstant.PRODUCT_SOLD == product.getStatus()) {
            throw new BusinessException(400, "已售出商品不可下架");
        }
        product.setStatus(CommonConstant.PRODUCT_OFF_SHELF);
        productMapper.updateById(product);
    }

    @Override
    public void delete(Long id) {
        Product product = requireOwnProduct(id);
        if (CommonConstant.PRODUCT_SOLD == product.getStatus()) {
            throw new BusinessException(400, "已售出商品不可删除");
        }
        productMapper.deleteById(id);
    }

    @Override
    public PageResult<Map<String, Object>> myProducts(Integer status, Long pageNum, Long pageSize) {
        Long userId = UserContext.getUserId();
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("seller_id", userId);
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Product> page = new Page<>(pageNum, pageSize);
        Page<Product> result = productMapper.selectPage(page, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream()
                .map(p -> toCard(p, false))
                .collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<Map<String, Object>> sellerProducts(Long sellerId, Long pageNum, Long pageSize) {
        QueryWrapper<Product> wrapper = new QueryWrapper<>();
        wrapper.eq("seller_id", sellerId).eq("status", CommonConstant.PRODUCT_ON_SALE)
                .orderByDesc("create_time");
        Page<Product> page = new Page<>(pageNum, pageSize);
        Page<Product> result = productMapper.selectPage(page, wrapper);
        List<Map<String, Object>> records = result.getRecords().stream()
                .map(p -> toCard(p, false))
                .collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    @Transactional
    public boolean toggleFavorite(Long productId) {
        Long userId = UserContext.getUserId();
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(400, "商品不存在");
        }
        Favorite exist = favoriteMapper.selectOne(new QueryWrapper<Favorite>()
                .eq("user_id", userId).eq("product_id", productId));
        if (exist != null) {
            favoriteMapper.deleteById(exist.getId());
            int count = (product.getFavoriteCount() == null ? 0 : product.getFavoriteCount());
            product.setFavoriteCount(Math.max(0, count - 1));
            productMapper.updateById(product);
            return false;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setCreateTime(LocalDateTime.now());
        favoriteMapper.insert(favorite);
        product.setFavoriteCount((product.getFavoriteCount() == null ? 0 : product.getFavoriteCount()) + 1);
        productMapper.updateById(product);
        return true;
    }

    @Override
    public PageResult<Map<String, Object>> myFavorites(Long pageNum, Long pageSize) {
        Long userId = UserContext.getUserId();
        Page<Favorite> favPage = new Page<>(pageNum, pageSize);
        Page<Favorite> result = favoriteMapper.selectPage(favPage, new QueryWrapper<Favorite>()
                .eq("user_id", userId).orderByDesc("create_time"));
        List<Long> productIds = result.getRecords().stream().map(Favorite::getProductId).collect(Collectors.toList());
        Map<Long, Product> productMap = productIds.isEmpty() ? Collections.emptyMap()
                : productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
        List<Map<String, Object>> records = result.getRecords().stream().map(fav -> {
            Product p = productMap.get(fav.getProductId());
            Map<String, Object> card = p == null ? null : toCard(p, true);
            if (card != null) {
                card.put("favoriteTime", fav.getCreateTime());
            }
            return card;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    // --------------------------------------------------------------------- 私有辅助

    private void fillProduct(Product product, ProductDTO dto) {
        product.setCategoryId(dto.getCategoryId());
        product.setTitle(dto.getTitle());
        product.setDescription(dto.getDescription());
        product.setImages(dto.getImages() == null ? null : String.join(",", dto.getImages()));
        product.setPrice(dto.getPrice());
        product.setOriginalPrice(dto.getOriginalPrice());
        product.setCondition(dto.getCondition());
        product.setLocation(dto.getLocation());
    }

    private Product requireOwnProduct(Long id) {
        Long userId = UserContext.getUserId();
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(400, "商品不存在");
        }
        if (!product.getSellerId().equals(userId)) {
            throw new BusinessException(403, "无权操作他人商品");
        }
        return product;
    }

    private boolean currentFavorited(Long productId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        Long count = favoriteMapper.selectCount(new QueryWrapper<Favorite>()
                .eq("user_id", userId).eq("product_id", productId));
        return count != null && count > 0;
    }

    private Map<String, Object> toCard(Product p, Boolean favorited) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId());
        map.put("sellerId", p.getSellerId());
        map.put("categoryId", p.getCategoryId());
        map.put("title", p.getTitle());
        map.put("description", p.getDescription());
        map.put("images", splitImages(p.getImages()));
        map.put("price", p.getPrice());
        map.put("originalPrice", p.getOriginalPrice());
        map.put("condition", p.getCondition());
        map.put("location", p.getLocation());
        map.put("status", p.getStatus());
        map.put("viewCount", p.getViewCount());
        map.put("favoriteCount", p.getFavoriteCount());
        map.put("createTime", p.getCreateTime());

        Category category = categoryMapper.selectById(p.getCategoryId());
        map.put("categoryName", category == null ? "其他" : category.getName());

        SysUser seller = userMapper.selectById(p.getSellerId());
        map.put("sellerNickname", seller == null ? "已注销用户" : seller.getNickname());
        map.put("sellerAvatar", seller == null ? null : seller.getAvatar());
        map.put("sellerCollege", seller == null ? null : seller.getCollege());
        if (favorited != null) {
            map.put("isFavorited", favorited);
        }
        return map;
    }

    private List<String> splitImages(String images) {
        if (!StringUtils.hasText(images)) {
            return Collections.emptyList();
        }
        return Arrays.stream(images.split(",")).filter(StringUtils::hasText).collect(Collectors.toList());
    }
}
