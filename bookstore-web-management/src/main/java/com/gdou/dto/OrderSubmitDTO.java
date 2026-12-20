package com.gdou.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 提交订单参数
 */
@Data
public class OrderSubmitDTO {
    @NotNull(message = "收货地址不能为空")
    private Long addressId;

    /**
     要结算的图书 ID 列表。
     为空 / null 时表示结算购物车中所有“已勾选”的商品。
     */
    private List<Long> bookIds;
}
