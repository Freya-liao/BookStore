package com.gdou.controller.admin;

import com.gdou.common.PageResult;
import com.gdou.common.Result;
import com.gdou.dto.BookDTO;
import com.gdou.dto.BookQueryDTO;
import com.gdou.service.BookService;
import com.gdou.vo.BookVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端图书管理：入库、编辑、上下架、删除、列表
 * 拦截器已校验 /admin/** 必须为 admin角色
 */
@RestController
@RequestMapping("/admin/book")
public class AdminBookController {
    @Autowired
    private BookService bookService;

    // 图书列表（含下架图书）
    @GetMapping("/list")
    public Result<PageResult<BookVO>> list(BookQueryDTO query) {
        return Result.success(bookService.adminList(query));
    }

    // 新增图书（入库）
    @PostMapping
    public Result<Void> create(@Valid @RequestBody BookDTO dto) {
        bookService.create(dto);
        return Result.success();
    }

    // 编辑图书
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody BookDTO dto) {
        bookService.update(id, dto);
        return Result.success();
    }

    // 上架/下架切换
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id) {
        bookService.toggleStatus(id);
        return Result.success();
    }

    // 逻辑删除图书
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return Result.success();
    }
}
