package com.gdou.service;

import com.gdou.common.PageResult;
import com.gdou.dto.CommentDTO;
import com.gdou.vo.CommentVO;

import java.util.List;

/**
  评论业务接口
 */
public interface CommentService {
    /**
      发表评论
     */
    void post(Integer userId, CommentDTO dto);

    /**
      某本书的评论列表（含用户昵称头像）
     */
    List<CommentVO> listByBook(Integer bookId);

    /**
      删除评论：本人或管理员
     */
    void delete(Integer id, Integer userId);

    /**
      管理员：分页查询全部评论
     */
    PageResult<CommentVO> listAll(Integer current, Integer size);
}