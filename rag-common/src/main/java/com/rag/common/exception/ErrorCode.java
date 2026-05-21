package com.rag.common.exception;

public enum ErrorCode {
    SUCCESS(0, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),
    LLM_API_ERROR(5001, "LLM API 调用失败"),
    EMBEDDING_ERROR(5002, "向量化失败"),
    FILE_TOO_LARGE(4001, "文件大小超过限制"),
    UNSUPPORTED_FILE_TYPE(4002, "不支持的文件类型");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
}
