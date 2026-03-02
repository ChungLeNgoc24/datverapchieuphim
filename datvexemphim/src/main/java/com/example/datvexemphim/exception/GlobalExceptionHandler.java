package com.example.datvexemphim.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Helper tạo cấu trúc lỗi thống nhất
    private Map<String, Object> createErrorBody(String message, HttpStatus status) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return body;
    }

    /**
     * 1. Bắt lỗi nghiệp vụ (AppException)
     */
    @ExceptionHandler(AppException.class)
    public ResponseEntity<Map<String, Object>> handleAppException(AppException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(createErrorBody(e.getMessage(), HttpStatus.BAD_REQUEST));
    }

    /**
     * 2. Bắt lỗi Phân quyền (Access Denied)
     * Rất quan trọng khi dùng @PreAuthorize("hasRole('ADMIN')")
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(createErrorBody("Bạn không có quyền truy cập chức năng này!", HttpStatus.FORBIDDEN));
    }

    /**
     * 3. Bắt lỗi Validation (@Valid trên DTO)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });

        Map<String, Object> body = createErrorBody("Dữ liệu đầu vào không hợp lệ", HttpStatus.BAD_REQUEST);
        body.put("details", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * 4. Bắt lỗi hệ thống (Global)
     */
    /*@ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception e) {
        // Log lỗi tại đây nếu cần thiết
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorBody("Đã có lỗi hệ thống xảy ra: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
    }*/
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(Exception e) {
        e.printStackTrace(); // Dòng này cực kỳ quan trọng để debug lỗi SQL
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createErrorBody("Lỗi: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
    }
}