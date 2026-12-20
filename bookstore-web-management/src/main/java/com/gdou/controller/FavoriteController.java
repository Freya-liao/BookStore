package com.gdou.controller;

import com.gdou.common.PageResult;
import com.gdou.common.Result;
import com.gdou.service.FavoriteService;
import com.gdou.util.UserContext;
import com.gdou.vo.BookVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏接口
 */
@RestController
@RequestMapping("/favorite")
public class FavoriteController {
    @Autowired
    private FavoriteService favoriteService;

    /** 收藏/取消收藏，返回操作后状态 */
    @PostMapping("/{bookId}")
    public Result<Boolean> toggle(@PathVariable Integer bookId) {
        return Result.success(favoriteService.toggle(UserContext.getUserId().intValue(), bookId));
    }

    /** 当前用户是否已收藏 */
    @GetMapping("/is/{bookId}")
    public Result<Boolean> isFavorite(@PathVariable Integer bookId) {
        return Result.success(favoriteService.isFavorite(UserContext.getUserId().intValue(), bookId));
    }

    /** 图书收藏数（公开，可用于热门排序） */
    @GetMapping("/count/{bookId}")
    public Result<Integer> count(@PathVariable Integer bookId) {
        return Result.success(favoriteService.countByBookId(bookId));
    }

    /** 我的收藏列表 */
    @GetMapping("/list")
    public Result<PageResult<BookVO>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "12") Integer size) {
        return Result.success(favoriteService.listMy(UserContext.getUserId().intValue(), current, size));
    }
}
