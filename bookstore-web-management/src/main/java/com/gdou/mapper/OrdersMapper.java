package com.gdou.mapper;

import com.gdou.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/** 订单主表 Mapper */
@Mapper
public interface OrdersMapper {
    int insert(Orders orders);
    Orders selectById(@Param("id") Long id);
    int updateById(Orders orders);
    int deleteById(@Param("id") Long id);
    List<Orders> selectMyOrders(@Param("userId") Integer userId, @Param("status") Integer status);
    Long countMyOrders(@Param("userId") Integer userId, @Param("status") Integer status);
    List<Orders> selectAllOrders(@Param("status") Integer status);
    Long countAllOrders(@Param("status") Integer status);
    BigDecimal sumSales();
}
