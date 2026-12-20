package com.gdou.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookDTO {
    @NotBlank(message = "书名不能为空")
    @Size(max = 100, message = "书名最多 100 字")
    private String bookName;

    @NotBlank(message = "作者不能为空")
    @Size(max = 50, message = "作者最多 50 字")
    private String author;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "价格必须大于 0")
    private BigDecimal price;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;

    /** 封面 URL，由 OSS 文件上传接口返回 */
    @NotBlank(message = "封面不能为空")
    private String cover;

    private String description;

    @NotNull(message = "分类不能为空")
    private Integer categoryId;

    /** 1 上架 / 0 下架，默认上架 */
    private Integer status = 1;
}
