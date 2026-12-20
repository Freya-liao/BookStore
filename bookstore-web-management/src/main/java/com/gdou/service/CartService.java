package com.gdou.service;

import com.gdou.dto.CartAddDTO;
import com.gdou.dto.CartUpdateDTO;
import com.gdou.vo.CartVO;

import java.util.List;

/**
 * 购物车业务接口
 */
public interface CartService {
    /** 全部购物车项 */
    List<CartVO> getCart(Integer userId);

    /** 已勾选的购物车项 */
    List<CartVO> getSelected(Integer userId);

    /** 加入购物车（已存在则累加数量） */
    void add(Integer userId, CartAddDTO dto);

    /** 修改数量 / 勾选状态 */
    void update(Integer userId, CartUpdateDTO dto);

    /** 删除单个购物车项（按 bookId） */
    void remove(Integer userId, Long bookId);

    /** 批量删除（下单成功后调用） */
    void removeBooks(Integer userId, List<Long> bookIds);

    /** 清空购物车 */
    void clear(Integer userId);

    /** 购物车商品种类数 */
    Long count(Integer userId);
}
