package com.gdou.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cart {
    private Long id;

    private Integer userId;

    private Long bookId;

    private Integer quantity;

    /** 加入购物车时的单价快照 */
    private BigDecimal price;

    /** 是否勾选：1 是，0 否 */
    private Integer selected;

    private LocalDateTime createTime;
}
