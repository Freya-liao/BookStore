package com.gdou.mapper;

import com.gdou.entity.Comment;
import com.gdou.vo.CommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
/** 评论 Mapper */
public interface CommentMapper {
    int insert(Comment comment);
    Comment selectById(@Param("id") Integer id);
    int deleteById(@Param("id") Integer id);
    List<CommentVO> selectCommentVO(@Param("bookId") Integer bookId);
    Integer countByBookId(@Param("bookId") Integer bookId);
    List<Comment> selectAdminList();
    Long countAdminList();
}
