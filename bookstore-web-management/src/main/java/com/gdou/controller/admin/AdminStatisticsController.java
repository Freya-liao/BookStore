package com.gdou.controller.admin;

import com.gdou.common.Result;
import com.gdou.mapper.BookMapper;
import com.gdou.mapper.CommentMapper;
import com.gdou.mapper.OrdersMapper;
import com.gdou.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理端数据概览 Controller
 * 一次性返回首页仪表盘需要的各项统计数据
 */

@RestController
@RequestMapping("/admin/statistics")
public class AdminStatisticsController {
    @Autowired // 注入图书 Mapper，用于统计图书数量
    private BookMapper bookMapper;

    @Autowired // 注入用户 Mapper，用于统计用户数量
    private UserMapper userMapper;

    @Autowired // 注入订单 Mapper，用于统计订单数量和销售额
    private OrdersMapper ordersMapper;

    @Autowired // 注入评论 Mapper，用于统计评论数量
    private CommentMapper commentMapper;

    /**
     * 查询数据概览。
     *
     * @return 一个 Map，包含图书数、用户数、订单数、评论数、销售额
     */
    @GetMapping("/overview") // GET /admin/statistics/overview；路径里不要有空格
    public Result<Map<String, Object>> overview() {

        // 创建一个 Map，用来存放各项统计数据，最后整体返回给前端
        Map<String, Object> data = new HashMap<>();

        // 图书总数：三个参数 keyword/categoryId/status 都传 null，表示不加任何筛选，统计全部图书
        data.put("bookCount", bookMapper.countAdminBooks(null, null, null));

        // 用户总数：统计 user 表全部用户
        data.put("userCount", userMapper.countUserList());

        // 订单总数：status 传 null，表示不分状态，统计全部订单
        data.put("orderCount", ordersMapper.countAllOrders(null));

        // 评论总数：统计 comment 表全部评论
        data.put("commentCount", commentMapper.countAdminList());

        // 销售额：SQL 里是 SUM(total_amount) 且排除 status=4（已取消）的订单；
        data.put("salesAmount", ordersMapper.sumSales());

        // 把装满统计数据的 Map 包装成统一成功响应返回
        return Result.success(data);
    }
}
