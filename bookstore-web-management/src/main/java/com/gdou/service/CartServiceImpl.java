package com.gdou.service;

import com.gdou.common.BusinessException;
import com.gdou.common.ResultCode;
import com.gdou.dto.CartAddDTO;
import com.gdou.dto.CartUpdateDTO;
import com.gdou.entity.Book;
import com.gdou.entity.Cart;
import com.gdou.mapper.BookMapper;
import com.gdou.mapper.CartMapper;
import com.gdou.vo.CartVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 购物车业务实现 */
@Service
public class CartServiceImpl implements CartService {
    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private BookMapper bookMapper;

    @Override
    public List<CartVO> getCart(Integer userId) {
        return cartMapper.selectCartVO(userId, null);
    }

    @Override
    public List<CartVO> getSelected(Integer userId) {
        return cartMapper.selectCartVO(userId, 1);
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Integer userId, CartAddDTO dto) {
        Book book = bookMapper.selectById(dto.getBookId());
        if (book == null || book.getStatus() == null || book.getStatus() != 1) {
            throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
        }
        Cart exist = cartMapper.selectByUserAndBook(userId, dto.getBookId());
        int wanted = dto.getQuantity() + (exist == null ? 0 : exist.getQuantity());
        if (book.getStock() == null || book.getStock() < wanted) {
            throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
        }
        if (exist != null) {
            Cart update = new Cart();
            update.setId(exist.getId());
            update.setQuantity(wanted);
            update.setSelected(1);
            cartMapper.updateById(update);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setBookId(dto.getBookId());
            cart.setQuantity(dto.getQuantity());
            cart.setPrice(book.getPrice());
            cart.setSelected(1);
            cartMapper.insert(cart);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Integer userId, CartUpdateDTO dto) {
        Cart cart = cartMapper.selectByUserAndBook(userId, dto.getBookId());
        if (cart == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (dto.getQuantity() != null) {
            Book book = bookMapper.selectById(dto.getBookId());
            if (book == null || book.getStock() == null || book.getStock() < dto.getQuantity()) {
                throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
            }
            cart.setQuantity(dto.getQuantity());
        }
        if (dto.getSelected() != null) cart.setSelected(dto.getSelected());
        cartMapper.updateById(cart);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Integer userId, Long bookId) {
        cartMapper.deleteByUserAndBook(userId, bookId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeBooks(Integer userId, List<Long> bookIds) {
        if (bookIds != null && !bookIds.isEmpty()) cartMapper.deleteByUserAndBookIds(userId, bookIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clear(Integer userId) {
        cartMapper.deleteByUserId(userId);
    }

    @Override
    public Long count(Integer userId) {
        return cartMapper.countByUserId(userId);
    }
}
