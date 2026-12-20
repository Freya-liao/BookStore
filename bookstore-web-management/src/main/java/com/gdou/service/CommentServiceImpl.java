package com.gdou.service;

import cn.hutool.core.bean.BeanUtil;
import com.gdou.common.BusinessException;
import com.gdou.common.PageResult;
import com.gdou.common.ResultCode;
import com.gdou.dto.CommentDTO;
import com.gdou.entity.Book;
import com.gdou.entity.Comment;
import com.gdou.entity.User;
import com.gdou.mapper.BookMapper;
import com.gdou.mapper.CommentMapper;
import com.gdou.mapper.UserMapper;
import com.gdou.util.UserContext;
import com.gdou.vo.CommentVO;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 评论业务实现 */
@Service
public class CommentServiceImpl implements CommentService{
    @Autowired
    private CommentMapper commentMapper;

    // 注入图书 Mapper：发表评论前要确认"这本书存在且已上架"
    @Autowired
    private BookMapper bookMapper;

    // 注入用户 Mapper：管理端评论列表要查出评论者的昵称、头像
    @Autowired
    private UserMapper userMapper;

    /**
      发表评论
     */
    @Override
    @Transactional(rollbackFor = Exception.class)// 加事务，出错回滚
    public void post(Integer userId, CommentDTO dto) {
        // 1.根据 bookId 查这本书（dto 里是 Integer，转 long 传给 Mapper）
        Book book = bookMapper.selectById(dto.getBookId().longValue());

        // 2.书不存在、或状态为 null、或不是上架状态(status!=1) -> 抛"图书不存在或已下架"
        if (book == null || book.getStatus() == null || book.getStatus() != 1) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);   // code=1003
        }

        // 3.校验通过，组装 Comment 实体
        Comment comment = new Comment();
        comment.setUserId(userId);              // 评论人 = 当前登录用户（不是前端传的，防伪造）
        comment.setBookId(dto.getBookId());     // 评论哪本书
        comment.setContent(dto.getContent());   // 评论内容

        // 4.插入数据库
        commentMapper.insert(comment);
    }

    /**
      查询某本书的评论列表（公开接口，前台图书详情页用）
     */
    @Override
    public List<CommentVO> listByBook(Integer bookId) {
        // 直接调Mapper的关联查询：comment表LEFT JOIN user表，一次查出评论 + 用户信息
        return commentMapper.selectCommentVO(bookId);
    }

    /**
      删除评论
      权限规则：本人可以删自己的评论；管理员可以删任何人的
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id, Integer userId) {
        // 1.先查这条评论存不存在
        Comment comment = commentMapper.selectById(id);
        if (comment == null) throw new BusinessException(ResultCode.NOT_FOUND);  // 不存在 -> 404

        // 2.权限校验：不是管理员，且不是评论本人 -> 无权删除
        if (!UserContext.isAdmin() && !comment.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NO_PERMISSION);   // code=1009无权操作他人资源
        }
        // 说明：isAdmin()读的是UserContext里的role；comment.getUserId().equals(userId) 判断是不是本人

        // 3.有权限，执行删除
        commentMapper.deleteById(id);
    }

    /**
      管理端：分页查询全部评论
     */
    @Override
    public PageResult<CommentVO> listAll(Integer current, Integer size) {
        // 1. 开启分页：下面的第一条查询会被PageHelper自动加上LIMIT
        PageHelper.startPage(current, size);

        // 2. PageResult.of 包装分页信息(total/pages)，再用map把Comment转成CommentVO
        return PageResult.of(commentMapper.selectAdminList()).map(comment -> {
            // 2.1 实体拷贝：Comment -> CommentVO（同名字段自动复制）
            CommentVO vo = BeanUtil.copyProperties(comment, CommentVO.class);

            // 2.2 额外查评论人信息：用userId查user表
            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                // 查到了就补上昵称和头像（VO里这两个字段Comment表本身没有）
                vo.setNickname(user.getNickname());
                vo.setUserImage(user.getImage());
            }
            return vo;   // 返回组装好的VO
        });
    }
}
