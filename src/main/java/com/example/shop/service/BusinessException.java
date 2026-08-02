package com.example.shop.service;

/**
 * 业务异常，message 会直接展示给用户
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
