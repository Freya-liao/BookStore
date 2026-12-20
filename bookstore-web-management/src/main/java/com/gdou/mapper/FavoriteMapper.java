package com.gdou.mapper;

import com.gdou.entity.Favorite;
import com.gdou.vo.BookVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
/** 收藏 Mapper */
public interface FavoriteMapper {
    int insert(Favorite favorite);
    int deleteById(@Param("id") Integer id);
    Favorite selectByUserAndBook(@Param("userId") Integer userId, @Param("bookId") Integer bookId);
    Long countByUserAndBook(@Param("userId") Integer userId, @Param("bookId") Integer bookId);
    List<BookVO> selectFavoriteBooks(@Param("userId") Integer userId);
    Integer countByBookId(@Param("bookId") Integer bookId);
}
