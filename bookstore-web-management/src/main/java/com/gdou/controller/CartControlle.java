package com.gdou.controller;
import com.gdou.service.CartService;
import com.gdou.common.Result;
import com.gdou.dto.CartAddDTO;
import com.gdou.dto.CartUpdateDTO;
import com.gdou.util.UserContext;
import com.gdou.vo.CartVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车接口（需登录）
 */
@RestController
@RequestMapping("/cart")
public class CartControlle {
    @Autowired
    private CartService cartService;

    @GetMapping("/list")
    public Result<List<CartVO>> list() {
        return Result.success(cartService.getCart(UserContext.getUserId().intValue()));
    }

    /** 加入购物车 */
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CartAddDTO dto) {
        cartService.add(UserContext.getUserId().intValue(), dto);
        return Result.success();
    }

    /** 修改数量 / 勾选状态 */
    @PutMapping
    public Result<Void> update(@Valid @RequestBody CartUpdateDTO dto) {
        cartService.update(UserContext.getUserId().intValue(), dto);
        return Result.success();
    }

    /** 删除某个图书对应的购物车项 */
    @DeleteMapping("/{bookId}")
    public Result<Void> remove(@PathVariable Long bookId) {
        cartService.remove(UserContext.getUserId().intValue(), bookId);
        return Result.success();
    }

    /** 清空购物车 */
    @DeleteMapping("/clear")
    public Result<Void> clear() {
        cartService.clear(UserContext.getUserId().intValue());
        return Result.success();
    }

    @GetMapping("/count")
    public Result<Long> count() {
        return Result.success(cartService.count(UserContext.getUserId().intValue()));
    }
}
