package com.gdou.mapper;

import com.gdou.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 订单明细 Mapper */
@Mapper
public interface OrderItemMapper {
    int insert(OrderItem orderItem);
    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);
    int deleteByOrderId(@Param("orderId") Long orderId);
}
