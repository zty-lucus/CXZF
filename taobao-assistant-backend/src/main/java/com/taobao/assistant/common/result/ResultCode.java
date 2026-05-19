package com.taobao.assistant.common.result;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "没有权限"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 业务错误码 1xxx
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码错误"),
    USER_ALREADY_EXISTS(1003, "用户名已存在"),
    USER_DISABLED(1004, "用户已被禁用"),
    USER_EMAIL_NOT_MATCH(1005, "邮箱与注册时不一致"),
    USER_RESET_CODE_INVALID(1006, "重置码无效或已过期"),
    USER_AVATAR_UPLOAD_FAILED(1007, "头像上传失败"),

    // 商品相关 2xxx
    PRODUCT_NOT_FOUND(2001, "商品不存在"),
    PRODUCT_STATUS_ERROR(2002, "商品状态不允许此操作"),

    // 淘宝相关 3xxx
    TAOBAO_AUTH_EXPIRED(3001, "淘宝授权已过期，请重新授权"),
    TAOBAO_AUTH_NOT_FOUND(3002, "未找到淘宝授权信息"),
    TAOBAO_API_ERROR(3003, "淘宝API调用失败"),
    TAOBAO_UPLOAD_FAILED(3004, "商品上传淘宝失败"),

    // AI相关 4xxx
    AI_SERVICE_ERROR(4001, "AI服务调用失败"),
    AI_PARSE_ERROR(4002, "AI返回数据解析失败"),

    // 文件相关 5xxx
    FILE_UPLOAD_ERROR(5001, "文件上传失败"),
    FILE_NOT_FOUND(5002, "文件不存在"),
    FILE_DOWNLOAD_ERROR(5003, "文件下载失败"),

    // 竞品分析相关 6xxx
    ANALYSIS_NOT_FOUND(6001, "竞品分析记录不存在"),
    ANALYSIS_FAILED(6002, "竞品分析失败"),
    ANALYSIS_IN_PROGRESS(6003, "竞品分析进行中"),

    // AI改图相关 7xxx
    AI_IMAGE_TASK_NOT_FOUND(7001, "改图任务不存在"),
    AI_IMAGE_GENERATION_FAILED(7002, "AI图片生成失败"),
    AI_IMAGE_BG_REMOVAL_FAILED(7003, "AI抠图失败");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
