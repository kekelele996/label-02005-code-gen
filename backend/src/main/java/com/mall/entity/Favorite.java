package com.mall.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 收藏实体类
 */
@Data
public class Favorite {
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 商品ID */
    private Long productId;
    /** 创建时间 */
    private LocalDateTime createdAt;
    /** 关联的商品信息（查询时填充） */
    private Product product;
}
