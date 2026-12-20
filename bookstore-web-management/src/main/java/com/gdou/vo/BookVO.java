package com.gdou.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
/**图书展示对象（列表 / 详情 / 收藏列表共用）*/

@Data
public class BookVO {
    private Long id;
    private String bookName;
    private String author;
    private BigDecimal price;
    private Integer stock;
    private Integer sales;
    private String cover;
    private String description;
    private Integer categoryId;
    private String categoryName;
    private Integer status;
    private LocalDateTime createTime;

    /** 收藏数（详情接口填充，列表可为 null） */
    private Integer favoriteCount;

    /** 评论数（详情接口填充，列表可为 null） */
    private Integer commentCount;
}
