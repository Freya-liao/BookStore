package com.gdou.vo;

import com.gdou.entity.OrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**订单展示对象（含明细）*/

@Data
public class OrderVO {
    private Long id;

    private String orderNo;

    private Integer userId;

    private BigDecimal totalAmount;

    private Integer status;

    /** 状态中文：待付款/待发货/待收货/已完成/已取消 */
    private String statusText;

    private Long addressId;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private LocalDateTime createTime;

    private LocalDateTime payTime;

    /** 订单明细 */
    private List<OrderItem> items;

    public String getStatusText() {
        String[] texts = {"待付款", "已付款/待发货", "已发货/待收货", "已完成", "已取消"};
        return status != null && status >= 0 && status <= 4 ? texts[status] : "未知状态";
    }
}
