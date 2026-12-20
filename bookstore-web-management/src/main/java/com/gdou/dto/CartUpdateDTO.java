package com.gdou.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 修改购物车项参数
 */
@Data
public class CartUpdateDTO {
    @NotNull(message = "图书ID不能为空")
    private Long bookId;

    /** 数量，null 表示不改 */
    @Min(value = 1, message = "数量至少为 1")
    private Integer quantity;

    /** 勾选状态：1 勾选 / 0 取消，null 表示不改 */
    private Integer selected;
}
