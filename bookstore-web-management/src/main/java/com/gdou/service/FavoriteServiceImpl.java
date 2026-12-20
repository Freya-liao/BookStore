package com.gdou.service;

import com.gdou.common.BusinessException;
import com.gdou.common.PageResult;
import com.gdou.common.ResultCode;
import com.gdou.entity.Book;
import com.gdou.entity.Favorite;
import com.gdou.mapper.BookMapper;
import com.gdou.mapper.FavoriteMapper;
import com.gdou.vo.BookVO;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 收藏业务实现 */
@Service
public class FavoriteServiceImpl implements FavoriteService{
    @Autowired // 注入收藏表Mapper:负责收藏记录的增、删、查
    private FavoriteMapper favoriteMapper;

    @Autowired // 注入图书表Mapper：收藏前需要校验图书是否存在、是否上架
    private BookMapper bookMapper;

    /**
     切换收藏状态：
     原来未收藏 -> 本次执行收藏；
     原来已收藏 -> 本次执行取消收藏。
     @return true：本次操作后处于“已收藏”状态；
             false：本次操作后处于“未收藏”状态。
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务，方法抛出异常时回滚，保证操作要么成功要么失败
    public boolean toggle(Integer userId, Integer bookId) {

        // 1.先查询这本书，验证它是否存在、是否处于上架状态。
        Book book = bookMapper.selectById(bookId.longValue());

        // 2.如果图书不存在，或者 status 为空，或者 status 不等于 1，
        //    都视为“图书不存在或不可收藏”（本项目约定 status=1 表示上架）。
        if (book == null || book.getStatus() == null || book.getStatus() != 1) {
            // 抛出业务异常，由全局异常处理器统一转成 Result 返回前端。
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }

        // 3.查询当前用户是否已经收藏过这本书。
        //    正常数据下，同一个用户对同一本书最多有一条收藏记录。
        Favorite favorite = favoriteMapper.selectByUserAndBook(userId, bookId);

        // 4.如果查到了收藏记录，说明当前是“已收藏”，本次应该“取消收藏”。
        if (favorite != null) {
            // 根据收藏记录的主键 id，删除这条收藏记录。
            favoriteMapper.deleteById(favorite.getId());

            // 返回 false：操作完成后，该用户不再收藏这本书。
            return false;
        }

        // 5.没查到收藏记录，说明当前是“未收藏”，本次应该“新增收藏”。
        Favorite add = new Favorite();

        // 设置收藏记录所属的用户id。
        add.setUserId(userId);

        // 设置被收藏的图书id。
        add.setBookId(bookId);

        // 把收藏记录插入数据库。
        favoriteMapper.insert(add);

        // 返回true：操作完成后，该用户已经收藏这本书。
        return true;
    }

    /**
      判断某个用户是否收藏了某本书。
      @return true：已收藏；false：未收藏
     */
    @Override
    public boolean isFavorite(Integer userId, Integer bookId) {
        // 统计该用户对该图书的收藏记录条数，正常应为 0 或 1。
        // 条数大于0，说明至少存在一条收藏记录，即已收藏。
        return favoriteMapper.countByUserAndBook(userId, bookId) > 0;
    }

    /**
      统计某本书被收藏的总次数。
      @return 收藏总数；没有收藏记录时返回 0
     */
    @Override
    public Integer countByBookId(Integer bookId) {
        // 查询收藏表中，book_id 等于当前图书的记录总数。
        Integer count = favoriteMapper.countByBookId(bookId);

        // 聚合查询在某些情况下可能返回null，这里统一按 0 处理，避免前端拿到 null。
        return count == null ? 0 : count;
    }

    /**
      分页查询“我的收藏”图书列表。
      @return 当前页的收藏图书数据，以及总条数、总页数等分页信息
     */
    @Override // 实现 FavoriteService 接口中的 listMy 方法
    public PageResult<BookVO> listMy(Integer userId, Integer current, Integer size) {
        // 开启PageHelper 分页。
        // 注意:startPage 必须紧挨着后面第一条要执行的查询语句。
        PageHelper.startPage(current, size);

        // 查询当前用户的收藏图书列表。
        // PageHelper会拦截这条 SQL，自动补上 LIMIT，所以这里拿到的是“当前页数据”。
        List<BookVO> list = favoriteMapper.selectFavoriteBooks(userId);

        // 用PageResult.of包装查询结果。
        // 它内部会通过 PageInfo自动提取 total、pages、size、current等分页信息。
        // 这里不需要再调用 map，因为Mapper查出来的本身就是BookVO。
        return PageResult.of(list);
    }
}
