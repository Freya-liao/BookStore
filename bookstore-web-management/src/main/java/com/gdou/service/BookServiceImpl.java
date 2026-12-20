package com.gdou.service;

import cn.hutool.core.bean.BeanUtil;
import com.gdou.common.BusinessException;
import com.gdou.common.PageResult;
import com.gdou.common.ResultCode;
import com.gdou.dto.BookDTO;
import com.gdou.dto.BookQueryDTO;
import com.gdou.entity.Book;
import com.gdou.entity.Category;
import com.gdou.mapper.BookMapper;
import com.gdou.mapper.CategoryMapper;
import com.gdou.mapper.CommentMapper;
import com.gdou.mapper.FavoriteMapper;
import com.gdou.vo.BookVO;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private CommentMapper commentMapper;


        @Override
        public PageResult<BookVO> queryPage(BookQueryDTO dto) {
            List<BookVO> all = bookMapper.selectBookPage(null, null, null, null, null);

            // 搜索（书名/作者）
            if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
                String kw = dto.getKeyword();
                all = all.stream().filter(v ->
                        (v.getBookName() != null && v.getBookName().contains(kw)) ||
                                (v.getAuthor() != null && v.getAuthor().contains(kw))).toList();
            }
            // 价格区间
            if (dto.getMinPrice() != null) {
                all = all.stream().filter(v -> v.getPrice() != null
                        && v.getPrice().compareTo(dto.getMinPrice()) >= 0).toList();
            }
            if (dto.getMaxPrice() != null) {
                all = all.stream().filter(v -> v.getPrice() != null
                        && v.getPrice().compareTo(dto.getMaxPrice()) <= 0).toList();
            }
            // 分类
            if (dto.getCategoryId() != null) {
                all = all.stream().filter(v -> dto.getCategoryId().equals(v.getCategoryId())).toList();
            }

            // 排序
            if ("hot".equals(dto.getSort())) {
                all = all.stream().sorted((a, b) ->
                        (a.getSales() == null ? 0 : a.getSales()) - (b.getSales() == null ? 0 : b.getSales())).toList();
            } else if ("price_asc".equals(dto.getSort())) {
                all = all.stream().sorted((a, b) ->
                        a.getPrice().compareTo(b.getPrice())).toList();
            } else if ("price_desc".equals(dto.getSort())) {
                all = all.stream().sorted((a, b) ->
                        b.getPrice().compareTo(a.getPrice())).toList();
            } else {
                all = all.stream().sorted((a, b) -> Long.compare(b.getId(), a.getId())).toList();
            }

            // 分页
            int c = dto.getCurrent() == null ? 1 : dto.getCurrent();
            int s = dto.getSize() == null ? 12 : dto.getSize();
            int from = Math.min((c - 1) * s, all.size());
            int to = Math.min(from + s, all.size());

            PageResult<BookVO> r = new PageResult<>();
            r.setRecords(all.subList(from, to));
            r.setTotal((long) all.size());
            r.setPages((long) Math.ceil(all.size() * 1.0 / s));
            r.setSize((long) s);
            r.setCurrent((long) c);
            return r;
        }

        @Override
        public BookVO getDetail(Long id) {
            Book book = bookMapper.selectById(id);
            if (book == null || book.getStatus() == null || book.getStatus() != 1) {
                throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
            }
            BookVO vo = BeanUtil.copyProperties(book, BookVO.class);
            Category category = categoryMapper.selectById(book.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getCategoryName());
            }
            Integer favCount = favoriteMapper.countByBookId(id.intValue());
            Integer cmtCount = commentMapper.countByBookId(id.intValue());
            vo.setFavoriteCount(favCount == null ? 0 : favCount);
            vo.setCommentCount(cmtCount == null ? 0 : cmtCount);
            return vo;
        }

        @Override
        public List<BookVO> hotBooks(Integer limit) {
            PageHelper.startPage(1, limit == null ? 8 : limit);
            return bookMapper.selectHotBooks();
        }

        @Override
        @Transactional(rollbackFor = Exception.class)
        public void create(BookDTO dto) {
            Book book = BeanUtil.copyProperties(dto, Book.class);
            if (book.getStatus() == null) book.setStatus(1);
            book.setIsDeleted(0);
            book.setSales(0);
            bookMapper.insert(book);
        }

        @Override
        @Transactional(rollbackFor = Exception.class)
        public void update(Long id, BookDTO dto) {
            if (bookMapper.selectById(id) == null) {
                throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
            }
            Book book = BeanUtil.copyProperties(dto, Book.class);
            book.setId(id);
            bookMapper.updateById(book);
        }

        @Override
        @Transactional(rollbackFor = Exception.class)
        public void toggleStatus(Long id) {
            Book book = bookMapper.selectById(id);
            if (book == null) throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
            Book update = new Book();
            update.setId(id);
            update.setStatus(book.getStatus() != null && book.getStatus() == 1 ? 0 : 1);
            bookMapper.updateById(update);
        }

        @Override
        @Transactional(rollbackFor = Exception.class)
        public void delete(Long id) {
            if (bookMapper.selectById(id) == null) {
                throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
            }
            bookMapper.deleteById(id);
        }

        @Override
        public PageResult<BookVO> adminList(BookQueryDTO dto) {
            PageHelper.startPage(dto.getCurrent(), dto.getSize());
            return PageResult.of(bookMapper.selectAdminBooks(dto.getKeyword(), dto.getCategoryId(), dto.getStatus()))
                    .map(book -> {
                        BookVO vo = BeanUtil.copyProperties(book, BookVO.class);
                        Category category = categoryMapper.selectById(book.getCategoryId());
                        if (category != null) vo.setCategoryName(category.getCategoryName());
                        return vo;
                    });
        }
    }


