package com.gdou.controller.admin;

import com.gdou.common.PageResult;
import com.gdou.common.Result;
import com.gdou.service.CommentService;
import com.gdou.util.UserContext;
import com.gdou.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端评论管理
 */
@RestController
@RequestMapping("/admin/comment")
public class AdminCommentController {
    @Autowired
    private CommentService commentService;

    // @param current 当前页码，默认第 1 页
    // @param size    每页条数，默认 10 条
    @GetMapping("/list")
    public Result<PageResult<CommentVO>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
         // @return 分页后的评论数据
        return Result.success(commentService.listAll(current, size));
    }

    // 删除评论（本人或管理员）
    @DeleteMapping("/{id}")
    // @PathVariable：把URL中{id}的值取出来并转成Integer
    public Result<Void> delete(@PathVariable Integer id) {
        // 获取当前登录用户 ID：UserContext 里存的是 Long，Service 需要 Integer，故用 intValue() 转换
        // Service 内部会判断:只有评论作者本人或管理员才能删除
        commentService.delete(id, UserContext.getUserId().intValue());
        return Result.success();
    }
}
