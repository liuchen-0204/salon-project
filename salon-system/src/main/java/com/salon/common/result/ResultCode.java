package com.salon.common.result;

import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "服务器内部错误"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有权限"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    // 业务错误 1xxx
    USERNAME_EXISTS(1001, "用户名已存在"),
    USER_NOT_FOUND(1002, "用户不存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    USER_DISABLED(1004, "账号已被禁用"),
    PHONE_EXISTS(1005, "手机号已注册"),
    CODE_ERROR(1006, "验证码错误或已过期"),
    OLD_PASSWORD_ERROR(1007, "原密码错误"),

    // 预约业务 2xxx
    SCHEDULE_OCCUPIED(2001, "该时段已被预约"),
    APPOINTMENT_NOT_FOUND(2002, "预约不存在"),
    APPOINTMENT_STATUS_ERROR(2003, "预约状态不允许此操作"),
    APPOINTMENT_CANCEL_TIME_LIMIT(2004, "距预约开始不足2小时，无法取消"),

    // 发型师/作品 3xxx
    STYLIST_NOT_FOUND(3001, "发型师不存在"),
    PORTFOLIO_NOT_FOUND(3002, "作品不存在"),

    // 文件 4xxx
    FILE_UPLOAD_ERROR(4001, "文件上传失败"),
    FILE_TYPE_ERROR(4002, "文件格式不支持");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
