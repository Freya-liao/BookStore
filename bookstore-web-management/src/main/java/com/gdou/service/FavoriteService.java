package com.gdou.service;

import com.gdou.common.PageResult;
import com.gdou.vo.BookVO;

/**
 * 收藏业务接口
 */
public interface FavoriteService {
    /** 收藏 / 取消收藏，返回操作后是否已收藏 */
    boolean toggle(Integer userId, Integer bookId);

    /** 是否收藏 */
    boolean isFavorite(Integer userId, Integer bookId);

    /** 某本书的收藏数 */
    Integer countByBookId(Integer bookId);

    /** 我的收藏列表 */
    PageResult<BookVO> listMy(Integer userId, Integer current, Integer size);
}
