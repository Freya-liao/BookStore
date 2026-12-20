package com.gdou.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.gdou.common.BusinessException;
import com.gdou.common.PageResult;
import com.gdou.common.ResultCode;
import com.gdou.dto.OrderSubmitDTO;
import com.gdou.entity.Address;
import com.gdou.entity.Book;
import com.gdou.entity.OrderItem;
import com.gdou.entity.Orders;
import com.gdou.mapper.AddressMapper;
import com.gdou.mapper.BookMapper;
import com.gdou.mapper.OrderItemMapper;
import com.gdou.mapper.OrdersMapper;
import com.gdou.util.UserContext;
import com.gdou.vo.CartVO;
import com.gdou.vo.OrderVO;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 订单业务实现：下单、支付、取消、发货、收货是核心事务逻辑
 */
@Service
public class OrderServiceImpl implements OrderService{
    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private AddressMapper addressMapper;

    @Autowired
    private CartService cartService;

    /** 下单：校验地址 -> 校验库存 -> 生成订单与明细 -> 原子扣库存 -> 清理购物车 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(Integer userId, OrderSubmitDTO dto) {
        // 1.收货地址校验
        Address address = addressMapper.selectById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_FOUND);
        }

        // 2. 取出购物车中勾选的商品；若指定了 bookIds 则只结算指定商品
        List<CartVO> selected = cartService.getSelected(userId);
        if (dto.getBookIds() != null && !dto.getBookIds().isEmpty()) {
            Set<Long> ids = new HashSet<>(dto.getBookIds());
            selected = selected.stream()
                    .filter(item -> ids.contains(item.getBookId()))
                    .collect(Collectors.toList());
        }
        if (selected == null || selected.isEmpty()) {
            throw new BusinessException(ResultCode.CART_EMPTY);
        }

        // 3. 校验库存并按“当前售价”计算总金额（购物车里的 price 只是快照）
        BigDecimal total = BigDecimal.ZERO;
        for (CartVO item : selected) {
            Book book = bookMapper.selectById(item.getBookId());
            if (book == null || book.getStatus() == null || book.getStatus() != 1) {
                throw new BusinessException(ResultCode.BOOK_NOT_FOUND);
            }
            if (book.getStock() == null || book.getStock() < item.getQuantity()) {
                throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
            }
            total = total.add(book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        // 4. 生成订单主表
        Orders order = new Orders();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus(0);                       // 待付款
        order.setAddressId(address.getId());
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getDetailAddress());
        ordersMapper.insert(order);

        // 5. 生成明细 + 原子扣库存（WHERE stock >= qty 防超卖）
        List<Long> settledBookIds = new ArrayList<>();
        for (CartVO item : selected) {
            Book book = bookMapper.selectById(item.getBookId());

            OrderItem detail = new OrderItem();
            detail.setOrderId(order.getId());
            detail.setBookId(item.getBookId());
            detail.setBookName(book.getBookName());
            detail.setBookCover(book.getCover());
            detail.setUnitPrice(book.getPrice());          // 购买时单价快照
            detail.setQuantity(item.getQuantity());
            orderItemMapper.insert(detail);

            int rows = bookMapper.decreaseStock(item.getBookId(), item.getQuantity());
            if (rows != 1) {
                throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
            }
            settledBookIds.add(item.getBookId());
        }

        // 6. 删除已结算的购物车项
        cartService.removeBooks(userId, settledBookIds);
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long orderId, Integer userId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }
        if (order.getStatus() == null || order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        Orders update = new Orders();
        update.setId(orderId);
        update.setStatus(1);                       // 已付款/待发货
        update.setPayTime(LocalDateTime.now());
        ordersMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId, Integer userId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }
        Integer status = order.getStatus();
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }

        // 已付款的订单取消时回滚库存与销量
        if (status == 1) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(orderId);
            for (OrderItem item : items) {
                bookMapper.increaseStock(item.getBookId(), item.getQuantity());
            }
        }

        Orders update = new Orders();
        update.setId(orderId);
        update.setStatus(4);                       // 已取消
        ordersMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliver(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() == null || order.getStatus() != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        Orders update = new Orders();
        update.setId(orderId);
        update.setStatus(2);                       // 已发货/待收货
        ordersMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finish(Long orderId, Integer userId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!UserContext.isAdmin() && !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }
        if (order.getStatus() == null || order.getStatus() != 2) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        Orders update = new Orders();
        update.setId(orderId);
        update.setStatus(3);                       // 已完成
        ordersMapper.updateById(update);
    }

    @Override
    public PageResult<OrderVO> listMy(Integer userId, Integer current, Integer size, Integer status) {
        PageHelper.startPage(current, size);
        return PageResult.of(ordersMapper.selectMyOrders(userId, status)).map(this::toVO);
    }

    @Override
    public OrderVO getDetail(Long orderId, Integer userId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if (!UserContext.isAdmin() && !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.NO_PERMISSION);
        }
        return toVO(order);
    }

    @Override
    public PageResult<OrderVO> listAll(Integer current, Integer size, Integer status) {
        PageHelper.startPage(current, size);
        return PageResult.of(ordersMapper.selectAllOrders(status)).map(this::toVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long orderId) {
        if (ordersMapper.selectById(orderId) == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        orderItemMapper.deleteByOrderId(orderId);
        ordersMapper.deleteById(orderId);
    }

    /** Orders -> OrderVO，并填充明细 */
    private OrderVO toVO(Orders order) {
        OrderVO vo = BeanUtil.copyProperties(order, OrderVO.class);
        List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
        vo.setItems(items);
        return vo;
    }

    /** 订单号：DD + 时间戳 + 8 位随机码 */
    private String generateOrderNo() {
        return "DD" + DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss")
                + IdUtil.fastSimpleUUID().substring(0,8).toUpperCase();
    }
}
