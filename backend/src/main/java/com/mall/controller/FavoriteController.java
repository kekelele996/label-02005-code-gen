package com.mall.controller;

import com.mall.common.Result;
import com.mall.entity.Favorite;
import com.mall.entity.Product;
import com.mall.entity.User;
import com.mall.mapper.FavoriteMapper;
import com.mall.mapper.ProductMapper;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 收藏控制器
 * 所有接口均需要登录（由拦截器控制）
 */
@Slf4j
@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;

    /**
     * 获取当前用户的收藏列表（含商品信息）
     */
    @GetMapping("/list")
    public Result<?> list(HttpSession session) {
        User user = (User) session.getAttribute("user");
        log.debug("查询收藏列表: userId={}", user.getId());
        return Result.ok(favoriteMapper.findByUserId(user.getId()));
    }

    /**
     * 检查当前用户是否已收藏某个商品
     */
    @GetMapping("/check/{productId}")
    public Result<?> check(@PathVariable Long productId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        int count = favoriteMapper.countByUserAndProduct(user.getId(), productId);
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", count > 0);
        return Result.ok(result);
    }

    /**
     * 添加收藏
     */
    @PostMapping("/add/{productId}")
    public Result<?> add(@PathVariable Long productId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        log.info("添加收藏: userId={}, productId={}", user.getId(), productId);
        
        Product product = productMapper.findById(productId);
        if (product == null) {
            log.warn("添加收藏失败: productId={} 不存在", productId);
            return Result.error("商品不存在");
        }
        
        Favorite existing = favoriteMapper.findByUserAndProduct(user.getId(), productId);
        if (existing != null) {
            log.info("商品已收藏: userId={}, productId={}", user.getId(), productId);
            return Result.ok(null);
        }
        
        Favorite favorite = new Favorite();
        favorite.setUserId(user.getId());
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);
        log.info("收藏成功: userId={}, productId={}", user.getId(), productId);
        return Result.ok(null);
    }

    /**
     * 取消收藏（通过商品ID）
     */
    @DeleteMapping("/remove/{productId}")
    public Result<?> remove(@PathVariable Long productId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        log.info("取消收藏: userId={}, productId={}", user.getId(), productId);
        
        favoriteMapper.deleteByUserAndProduct(user.getId(), productId);
        return Result.ok(null);
    }

    /**
     * 取消收藏（通过收藏ID）
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        Favorite favorite = favoriteMapper.findById(id);
        if (favorite == null) {
            log.warn("删除收藏失败: favoriteId={} 不存在", id);
            return Result.error("收藏记录不存在");
        }
        if (!favorite.getUserId().equals(user.getId())) {
            log.warn("越权删除收藏: userId={}, favoriteId={}, ownerId={}", user.getId(), id, favorite.getUserId());
            return Result.error("无权操作他人的收藏");
        }
        favoriteMapper.deleteById(id);
        log.info("收藏删除: userId={}, favoriteId={}", user.getId(), id);
        return Result.ok(null);
    }
}
