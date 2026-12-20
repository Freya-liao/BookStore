package com.gdou.service;

import com.gdou.common.PageResult;
import com.gdou.dto.OrderSubmitDTO;
import com.gdou.vo.OrderVO;

/**
 订单业务接口
 */
public interface OrderService {
    /** 提交订单（购物车结算），返回订单 ID */
    Long submit(Integer userId, OrderSubmitDTO dto);

    /** 用户支付：0 待付款 -> 1 待发货 */
    void pay(Long orderId, Integer userId);

    /** 用户取消：0/1 -> 4，已付款则回滚库存 */
    void cancel(Long orderId, Integer userId);

    /** 管理员发货：1 -> 2 */
    void deliver(Long orderId);

    /** 确认收货：2 -> 3 */
    void finish(Long orderId, Integer userId);

    /** 我的订单分页 */
    PageResult<OrderVO> listMy(Integer userId, Integer current, Integer size, Integer status);

    /** 订单详情（本人或管理员） */
    OrderVO getDetail(Long orderId, Integer userId);

    /** 管理员：全部订单分页 */
    PageResult<OrderVO> listAll(Integer current, Integer size, Integer status);

    /** 管理员：删除订单及其明细 */
    void delete(Long orderId);
}
