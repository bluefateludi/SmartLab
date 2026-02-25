package com.lab.reservation.common;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // HTTP standard
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请重新登录"),
    FORBIDDEN(403, "拒绝访问"),
    NOT_FOUND(404, "请求的资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // User module 1001-1006
    USER_LOGIN_FAILED(1001, "用户名或密码错误"),
    USER_DISABLED(1002, "账号已被禁用"),
    CAPTCHA_ERROR(1003, "验证码错误"),
    USERNAME_EXISTS(1004, "用户名已存在"),
    USER_PENDING_APPROVAL(1005, "账号待管理员审核"),
    USER_REVIEW_STATUS_INVALID(1006, "仅待审核用户可执行审核操作"),

    // Equipment module 2001-2003
    EQUIPMENT_NOT_FOUND(2001, "设备不存在"),
    EQUIPMENT_UNAVAILABLE(2002, "设备当前不可用"),
    EQUIPMENT_RESERVED(2003, "设备已被预约"),

    // Reservation module 3001-3005
    TIME_SLOT_CONFLICT(3001, "预约时段冲突"),
    MAX_RESERVATION_EXCEEDED(3002, "超过最大预约数量限制"),
    CREDIT_INSUFFICIENT(3003, "信用积分不足"),
    CANCEL_TIMEOUT(3004, "已超过取消时间限制"),
    RESERVATION_PROCESSED(3005, "预约不存在或已被处理"),

    // Lab module 4001-4002
    LAB_NOT_FOUND(4001, "实验室不存在"),
    LAB_CLOSED(4002, "实验室已关闭");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
