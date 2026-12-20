package com.gdou.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {
    private Long id;

    private Long orderId;

    private Long bookId;

    private String bookName;

    private String bookCover;

    /** 购买时的单价快照，避免日后调价影响历史订单 */
    private BigDecimal unitPrice;

    private Integer quantity;
}
