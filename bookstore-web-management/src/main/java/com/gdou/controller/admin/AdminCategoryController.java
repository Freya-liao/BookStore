package com.gdou.controller.admin;

import com.gdou.common.Result;
import com.gdou.entity.Category;
import com.gdou.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端分类管理
 * 负责三个操作：
 1. 新增分类；
 2. 修改分类；
 3. 删除分类。
 */
@RestController
@RequestMapping("/admin/category")
public class AdminCategoryController {
    @Autowired
    private CategoryService categoryService;

    // 新增分类
    @PostMapping
    public Result<Void> create(@RequestBody Category category) {
        categoryService.create(category);// 调用Service层执行新增分类逻辑，比如校验分类名、写入数据库
        return Result.success();
    }

    // 修改分类
    @PutMapping
    public Result<Void> update(@RequestBody Category category) {
        // 调用Service层执行修改逻辑，Service 内部一般会根据 category.getId() 定位记录
        categoryService.update(category);
        return Result.success();
    }

    // 删除分类
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        // 调用Service层执行删除逻辑；如果该分类下还有图书，通常会在 Service 中拦截
        categoryService.delete(id);
        return Result.success();
    }
}
