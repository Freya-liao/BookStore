package com.gdou.controller.admin;

import com.gdou.common.PageResult;
import com.gdou.common.Result;
import com.gdou.service.OrderService;
import com.gdou.util.UserContext;
import com.gdou.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端订单管理 Controller。
 */
@RestController
@RequestMapping("/admin/order")
public class AdminOrderController {
    @Autowired // 注入订单业务层，Controller 不直接操作数据库
    private OrderService orderService;

    /**
     * 分页查询全部订单（管理端）。
     *
     * @param current 当前页码，默认第 1 页
     * @param size    每页条数，默认 10 条
     * @param status  订单状态筛选，可选；不传则查全部状态
     * @return 分页订单数据
     */
    @GetMapping("/list") // GET /admin/order/list；注意路径里不要有空格
    public Result<PageResult<OrderVO>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {

        // @RequestParam：从 URL 查询参数取值
        // status 的 required=false 表示可以不传（不传时为 null，Service 里不过滤状态）

        // 调用 Service 查询全部订单并分页，包装成成功响应返回
        return Result.success(orderService.listAll(current, size, status));
    }

    /**
     * 查询订单详情。
     * @param id 订单 ID，从 URL 路径获取
     * @return 订单详情（含订单明细）
     */
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {

        // @PathVariable：把 URL 中 {id} 取出来转成 Long
        // Service 内部会填充订单明细列表
        return Result.success(orderService.getDetail(id, UserContext.getUserId().intValue()));
    }

    /**
     * 发货：订单状态 1（待发货）-> 2（待收货）。
     * @param id 订单 ID
     * @return 操作结果，无业务数据
     */
    @PutMapping("/{id}/deliver")
    public Result<Void> deliver(@PathVariable Long id) {

        // 调用 Service 执行发货：校验订单状态后把状态改成 2
        orderService.deliver(id);

        // 返回操作成功响应
        return Result.success();
    }

    /**
     * 管理员强制完成订单。
     * @param id 订单 ID
     * @return 操作结果，无业务数据
     */
    @PutMapping("/{id}/finish") // PUT /admin/order/{id}/finish
    public Result<Void> finish(@PathVariable Long id) {

        // 调用 Service 完成订单。
        // 传入当前管理员 ID：Service 里判断管理员可越过"仅本人"限制，但仍要求订单状态为 2（待收货）
        orderService.finish(id, UserContext.getUserId().intValue());

        return Result.success();
    }

    /**
     * 删除订单。
     * @param id 订单 ID
     * @return 操作结果，无业务数据
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {

        // 调用 Service 删除：先删订单明细，再删订单主表
        orderService.delete(id);

        return Result.success();
    }
}
