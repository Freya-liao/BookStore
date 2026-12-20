package com.gdou.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Book {
    private Long id;

    private String bookName;

    private String author;

    private BigDecimal price;

    private Integer stock;

    private Integer sales;

    private String cover;

    private String description;

    private Integer categoryId;

    /** 上架状态：1 上架，0 下架 */
    private Integer status;

    /** 逻辑删除：1 已删除，0 正常（全局已配置，此处显式声明） */
    private Integer isDeleted;

    private LocalDateTime createTime;
}
