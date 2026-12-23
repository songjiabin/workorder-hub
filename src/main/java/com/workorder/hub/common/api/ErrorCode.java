package com.workorder.hub.common.api;

/**
 * 统一业务错误码枚举。
 *
 * <p>作用：将所有业务状态码与默认提示文案集中收口，避免在 Controller / Service 中
 * 到处硬编码数字（如 40001、40401）和字符串文案，方便前后端约定与后续维护。</p>
 */
public enum ErrorCode {

    // 请求处理成功（通常约定 0 表示成功，非 0 表示各类失败）
    SUCCESS(0, "ok"), // 入参缺失、JSON 格式错误或 Bean Validation 校验不通过
    PARAM_INVALID(40001, "请求参数校验失败"), // 按主键或唯一标识查询的目标资源不存在
    RESOURCE_NOT_FOUND(40401, "请求的资源不存在"), // 未预期的系统级异常兜底错误码，避免把内部堆栈直接暴露给调用方
    SYSTEM_ERROR(50000, "系统内部异常，请稍后重试");

    // 业务错误码数值，供前端判断具体错误类型
    private final int code;

    // 该错误码对应的默认中文提示文案，未传自定义信息时使用
    private final String defaultMessage;

    // 枚举构造方法：只能是 private（或省略不写，默认就是 private），防止外部随意 new 出未定义的错误码
    // code 为业务错误码数值，defaultMessage 为对应的默认提示信息
    private ErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    // 获取当前枚举项对应的业务错误码数值
    public int getCode() {
        return code;
    }

    // 获取当前枚举项对应的默认中文提示文案
    public String getDefaultMessage() {
        return defaultMessage;
    }
}
