package com.gdou.controller;

import com.gdou.common.PageResult;
import com.gdou.common.Result;
import com.gdou.dto.BookQueryDTO;
import com.gdou.service.BookService;
import com.gdou.service.CommentService;
import com.gdou.vo.BookVO;
import com.gdou.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/book")
public class BookController {
    @Autowired
    private BookService bookService;

    @Autowired
    private CommentService commentService;

    /**
     * 图书列表 / 搜索 / 分类筛选（公开）
     */
    @GetMapping("/list")
    public Result<PageResult<BookVO>> list(BookQueryDTO query) {
        return Result.success(bookService.queryPage(query));
    }

    /**
     * 首页热门图书（公开）
     */
    @GetMapping("/hot")
    public Result<List<BookVO>> hot(@RequestParam(defaultValue = "8") Integer limit) {
        return Result.success(bookService.hotBooks(limit));
    }

    /**
     * 图书详情（公开）
     */
    @GetMapping("/{id}")
    public Result<BookVO> detail(@PathVariable Long id) {
        return Result.success(bookService.getDetail(id));
    }

    /**
     * 图书评论列表（公开）
     */
    @GetMapping("/{id}/comments")
    public Result<List<CommentVO>> comments(@PathVariable Integer id) {
        return Result.success(commentService.listByBook(id));
    }
}

