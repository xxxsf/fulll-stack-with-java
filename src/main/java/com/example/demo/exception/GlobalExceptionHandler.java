package com.example.demo.exception; // 异常处理包：集中处理全局异常并返回统一响应体

import org.springframework.http.HttpStatus; // HTTP 状态码枚举
import org.springframework.http.ResponseEntity; // HTTP 响应体封装
import org.springframework.validation.FieldError; // 字段错误描述
import org.springframework.web.bind.MethodArgumentNotValidException; // Bean Validation 参数校验异常
import org.springframework.web.bind.annotation.ControllerAdvice; // 声明全局异常处理组件
import org.springframework.web.bind.annotation.ExceptionHandler; // 指定处理的方法

import java.util.HashMap; // Map 的具体实现
import java.util.Map; // 键值对数据结构

// 全局异常处理，捕获指定异常类型并返回统一格式
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理参数校验异常（@Valid 校验失败）：
     * - 收集所有字段错误，返回 400 状态码与错误详情
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, Object> body = new HashMap<>(); // 响应体数据
        body.put("code", "VALIDATION_ERROR"); // 自定义错误码
        Map<String, String> errors = new HashMap<>(); // 字段错误集合
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.put(fe.getField(), fe.getDefaultMessage()); // 字段名 -> 错误信息
        }
        body.put("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body); // 400 Bad Request
    }

    /**
     * 兜底异常处理：
     * - 捕获所有未显式处理的异常，返回 500 状态码与错误信息
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> body = new HashMap<>(); // 响应体
        body.put("code", "INTERNAL_ERROR"); // 自定义错误码
        body.put("message", ex.getMessage()); // 异常信息（生产建议屏蔽敏感信息）
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body); // 500 Internal Server Error
    }
}