package com.workorder.hub.common.api;

/**
 * 全局统一接口响应体（使用 Java 21 record 语法定义）。
 *
 * <p>这个类的作用就像一个“标准快递盒”：无论哪个接口成功还是失败，返回给前端的 JSON
 * 都固定长成 {"code": ..., "message": ..., "data": ...}，前端只需写一份统一的拦截器即可处理。</p>
 *
 * <p>关于 record 关键字（Java 16 正式引入）：
 * 声明下面这一行括号里的字段后，编译器会自动帮你生成：
 * 1. 所有字段均为 private final（创建后不可修改，保证响应数据安全）
 * 2. 一个包含全部字段的全参构造方法
 * 3. 与字段同名的取值方法：code()、message()、data()（注意不带 get 前缀）
 * 4. equals()、hashCode()、toString() 方法
 * 同时，Spring Boot 内置的 Jackson 可以直接把 record 序列化为标准 JSON，无需再装 Lombok。</p>
 *
 * @param <T>     泛型占位符，代表 data 字段里装的具体业务数据类型
 *                （可以是 String、某个 VO 对象、List 列表，或没有返回数据时用 Void）
 * @param code    业务状态码：0 表示成功，非 0 表示各类失败（对应 ErrorCode 枚举）
 * @param message 面向调用方/用户的中文提示信息
 * @param data    实际的业务返回数据，失败或无返回值时为 null
 */
public record Result<T>(
        // 业务状态码：0 表示成功，非 0 表示失败
        int code,
        // 面向前端或用户的提示信息
        String message,
        // 具体业务载荷数据，类型由泛型参数 T 决定
        T data) {

    // 静态工厂方法：构建“携带业务数据”的成功响应
    // data 为接口要返回给前端的实际数据；使用 <T> 让编译器根据传入参数自动推导返回类型
    public static <T> Result<T> ok(T data) {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getDefaultMessage(), data);
    }

    // 静态工厂方法：构建“不携带业务数据”的成功响应（适用于删除、更新状态等无返回体接口）
    // Void 表示 data 固定为空占位，这里直接复用 ok(null) 避免重复编写构造逻辑
    public static Result<Void> ok() {
        return ok(null);
    }

    // 静态工厂方法：使用错误码的默认提示文案构建失败响应
    // errorCode 为 ErrorCode 中预定义的业务错误码；这里直接复用下面带自定义文案的重载方法
    public static <T> Result<T> fail(ErrorCode errorCode) {
        return fail(errorCode, errorCode.getDefaultMessage());
    }

    // 静态工厂方法：使用自定义提示文案构建失败响应（例如把具体的校验错误原因或缺失的 ID 拼进 message）
    // errorCode 为业务错误码，customMessage 为本次返回的具体中文错误说明；失败时 data 统一置为 null
    public static <T> Result<T> fail(ErrorCode errorCode, String customMessage) {
        return new Result<>(errorCode.getCode(), customMessage, null);
    }
}
