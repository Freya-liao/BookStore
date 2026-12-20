package com.gdou.controller;

import com.gdou.common.PageResult;
import com.gdou.common.Result;
import com.gdou.dto.OrderSubmitDTO;
import com.gdou.service.OrderService;
import com.gdou.util.UserContext;
import com.gdou.vo.OrderVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
  前台订单接口（需登录）：下单、支付、取消、收货、我的订单
 */
@RestController
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;

    /** 购物车结算下单 */
    @PostMapping("/submit")
    public Result<Long> submit(@Valid @RequestBody OrderSubmitDTO dto) {
        return Result.success(orderService.submit(UserContext.getUserId().intValue(), dto));
    }

    /** 支付订单 */
    @PutMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.pay(id, UserContext.getUserId().intValue());
        return Result.success();
    }

    /** 取消订单 */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id, UserContext.getUserId().intValue());
        return Result.success();
    }

    /** 确认收货 */
    @PutMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable Long id) {
        orderService.finish(id, UserContext.getUserId().intValue());
        return Result.success();
    }

    /** 我的订单（可按状态筛选） */
    @GetMapping("/list")
    public Result<PageResult<OrderVO>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.listMy(UserContext.getUserId().intValue(), current, size, status));
    }

    /** 订单详情 */
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getDetail(id, UserContext.getUserId().intValue()));
    }
}
