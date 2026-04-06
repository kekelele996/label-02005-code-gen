package com.mall.mapper;

import com.mall.entity.Favorite;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface FavoriteMapper {
    Favorite findById(@Param("id") Long id);
    List<Favorite> findByUserId(@Param("userId") Long userId);
    Favorite findByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
    void insert(Favorite favorite);
    void deleteById(@Param("id") Long id);
    void deleteByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
    int countByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
}
