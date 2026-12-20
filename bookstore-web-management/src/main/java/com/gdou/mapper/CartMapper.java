package com.gdou.mapper;

import com.gdou.entity.Cart;
import com.gdou.vo.CartVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 购物车 Mapper */
@Mapper
public interface CartMapper {
    int insert(Cart cart);
    int updateById(Cart cart);
    Cart selectByUserAndBook(@Param("userId") Integer userId, @Param("bookId") Long bookId);
    int deleteByUserAndBook(@Param("userId") Integer userId, @Param("bookId") Long bookId);
    int deleteByUserAndBookIds(@Param("userId") Integer userId, @Param("bookIds") List<Long> bookIds);
    int deleteByUserId(@Param("userId") Integer userId);
    Long countByUserId(@Param("userId") Integer userId);
    List<CartVO> selectCartVO(@Param("userId") Integer userId, @Param("selected") Integer selected);
}
