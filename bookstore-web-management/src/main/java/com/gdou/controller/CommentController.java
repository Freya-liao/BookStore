package com.gdou.controller;

import com.gdou.common.Result;
import com.gdou.dto.CommentDTO;
import com.gdou.service.CommentService;
import com.gdou.util.UserContext;
import com.gdou.vo.CommentVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论接口：发表、查看、删除
 */
@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired
    private CommentService commentService;

    /** 发表评论 */
    @PostMapping
    public Result<Void> post(@Valid @RequestBody CommentDTO dto) {
        commentService.post(UserContext.getUserId().intValue(), dto);
        return Result.success();
    }

    /** 查看某本书的评论（公开） */
    @GetMapping("/list/{bookId}")
    public Result<List<CommentVO>> list(@PathVariable Integer bookId) {
        return Result.success(commentService.listByBook(bookId));
    }

    /** 删除评论（本人或管理员） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        commentService.delete(id, UserContext.getUserId().intValue());
        return Result.success();
    }
}
