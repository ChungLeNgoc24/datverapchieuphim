package com.example.datvexemphim.exception;

// Đây là class lỗi dùng chung cho toàn dự án
public class AppException extends RuntimeException {
    public AppException(String message) {
        super(message);
    }
}