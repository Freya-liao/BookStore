package com.gdou.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartVO {
    private Long id;

    private Integer userId;

    private Long bookId;

    private String bookName;

    private String author;

    private String cover;

    private BigDecimal price;

    private Integer quantity;

    private Integer selected;
    /** 小计 = 单价 × 数量 */
    private BigDecimal subtotal;
}
