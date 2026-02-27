package com.dancingclub.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 统一响应结果封装
 *
 * @param <T> 数据类型
 */
@Data
@Schema(description = "统一响应结果")
public class Result<T> {

    @Schema(description = "状态码，200表示成功")
    private Integer code;

    @Schema(description = "响应消息")
    private String msg;

    @Schema(description = "响应数据")
    private T data;

    /**
     * 成功响应（无数据）
     *
     * @return Result
     */
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("success");
        return result;
    }

    /**
     * 成功响应（有数据）
     *
     * @param data 数据
     * @return Result
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    /**
     * 成功响应（自定义消息）
     *
     * @param msg  消息
     * @param data 数据
     * @return Result
     */
    public static <T> Result<T> success(String msg, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }

    /**
     * 失败响应
     *
     * @param msg 错误消息
     * @return Result
     */
    public static <T> Result<T> fail(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }

    /**
     * 失败响应（自定义状态码）
     *
     * @param code 状态码
     * @param msg  错误消息
     * @return Result
     */
    public static <T> Result<T> fail(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

    /**
     * 参数错误响应
     *
     * @param msg 错误消息
     * @return Result
     */
    public static <T> Result<T> badRequest(String msg) {
        Result<T> result = new Result<>();
        result.setCode(400);
        result.setMsg(msg);
        return result;
    }

    /**
     * 未授权响应
     *
     * @param msg 错误消息
     * @return Result
     */
    public static <T> Result<T> unauthorized(String msg) {
        Result<T> result = new Result<>();
        result.setCode(401);
        result.setMsg(msg);
        return result;
    }

    /**
     * 禁止访问响应
     *
     * @param msg 错误消息
     * @return Result
     */
    public static <T> Result<T> forbidden(String msg) {
        Result<T> result = new Result<>();
        result.setCode(403);
        result.setMsg(msg);
        return result;
    }

    /**
     * 资源不存在响应
     *
     * @param msg 错误消息
     * @return Result
     */
    public static <T> Result<T> notFound(String msg) {
        Result<T> result = new Result<>();
        result.setCode(404);
        result.setMsg(msg);
        return result;
    }
}
