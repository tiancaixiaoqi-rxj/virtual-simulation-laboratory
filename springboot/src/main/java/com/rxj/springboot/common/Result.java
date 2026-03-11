package com.rxj.springboot.common;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Result {

    // 成功状态码
    public static final String CODE_SUCCESS = "200";
    // 认证错误状态码
    public static final String CODE_AUTH_ERROR = "401";
    // 系统错误状态码
    public static final String CODE_SYS_ERROR = "500";

    // 响应状态码
    private String code;
    // 响应消息
    private String msg;
    // 响应数据
    private Object data;

    /**
     * 成功响应（无数据返回）
     * @return 统一返回结果对象
     */
    public static Result success() {
        return new Result(CODE_SUCCESS, "请求成功", null);
    }

    /**
     * 成功响应（带数据返回）
     * @param data 要返回的数据
     * @return 统一返回结果对象
     */
    public static Result success(Object data) {
        return new Result(CODE_SUCCESS, "请求成功", data);
    }

    /**
     * 系统错误响应（使用默认系统错误状态码，自定义错误消息）
     * @param msg 错误消息
     * @return 统一返回结果对象
     */
    public static Result error(String msg) {
        return new Result(CODE_SYS_ERROR, msg, null);
    }

    /**
     * 自定义错误响应（自定义状态码和错误消息）
     * @param code 自定义状态码
     * @param msg  自定义错误消息
     * @return 统一返回结果对象
     */
    public static Result error(String code, String msg) {
        return new Result(code, msg, null);
    }

    /**
     * 认证错误响应（使用默认认证错误状态码，自定义错误消息）
     * @param msg 错误消息
     * @return 统一返回结果对象
     */
    public static Result authError(String msg) {
        return new Result(CODE_AUTH_ERROR, msg, null);
    }
}