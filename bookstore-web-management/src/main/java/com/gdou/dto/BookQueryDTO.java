package com.gdou.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookQueryDTO {
    /** 书名或作者关键词 */
    private String keyword;

    /** 分类 ID，null 表示全部分类 */
    private Integer categoryId;

    /** 排序方式：new 最新 / hot 最热 / price_asc / price_desc */
    private String sort = "new";

    /** 管理端筛选上架状态：1 上架 / 0 下架 */
    private Integer status;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    /** 确保当前页码为第一页*/
    private Integer current = 1;

    private Integer size = 10;
}
