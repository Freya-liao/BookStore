package com.gdou.controller.admin;

import com.gdou.common.PageResult;
import com.gdou.common.Result;
import com.gdou.service.UserService;
import com.gdou.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/user")
public class AdminUserController {
    @Autowired
    // 注入用户业务层，Controller 不直接操作数据库
    private UserService userService;

    /**
     * 分页查询用户列表。
     * @return 分页用户数据（UserVO，不含密码）
     */
    @GetMapping("/list")
    public Result<PageResult<UserVO>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {

        // @RequestParam：从 URL 查询参数取值，如 ?current=1&size=10
        // 两个参数都有默认值，前端不传也能访问

        // 调用 Service 分页查询用户列表，包装成成功响应返回
        // Service 内部用 PageHelper 分页，并转成 UserVO（过滤掉密码等敏感字段）
        return Result.success(userService.listUsers(current, size));
    }

    /**
     * 删除用户。
     */
    @DeleteMapping("/{id}") // DELETE /admin/user/{id}
    public Result<Void> delete(@PathVariable Integer id) {

        // @PathVariable：把 URL 中 {id} 取出来转成 Integer
        // 如 /admin/user/3，这里的 id 就是 3

        // 调用 Service 删除用户
        userService.deleteUser(id);

        // 返回操作成功响应
        return Result.success();
    }
}
