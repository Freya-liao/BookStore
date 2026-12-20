package com.gdou.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor

public enum ResultCode {
    SCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有权限访问"),
    NOT_FOUND(404, "资源不存在"),
    ERROR(500, "服务器内部错误"),

    /* 业务错误码 1000 起 */
    USER_EXISTS(1001, "用户名已存在"),
    LOGIN_ERROR(1002, "用户名或密码错误"),
    BOOK_NOT_FOUND(1003, "图书不存在或已下架"),
    STOCK_NOT_ENOUGH(1004, "库存不足"),
    CART_EMPTY(1005, "购物车没有选中的商品"),
    ADDRESS_NOT_FOUND(1006, "收货地址不存在"),
    ORDER_NOT_FOUND(1007, "订单不存在"),
    ORDER_STATUS_ERROR(1008, "订单状态不允许此操作"),
    NO_PERMISSION(1009, "无权操作他人资源"),
    FILE_UPLOAD_ERROR(1010, "文件上传失败");

    private final Integer code;
    private final String message;
}

