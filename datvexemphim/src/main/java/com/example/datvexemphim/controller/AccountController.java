package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.AccountDTO;
import com.example.datvexemphim.dto.ForgotPasswordRequest;
import com.example.datvexemphim.dto.ResetPasswordRequest;
import com.example.datvexemphim.entity.Account;
import com.example.datvexemphim.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin("*")
public class AccountController {

    @Autowired
    private AccountService accountService;

    // 1. Lấy tất cả tài khoản - Chỉ ADMIN (ROLE_ADMIN)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AccountDTO>> getAll() {
        return ResponseEntity.ok(accountService.getAll());
    }

    // 2. Lấy chi tiết - ADMIN hoặc Chính chủ
    @GetMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #username")
    public ResponseEntity<AccountDTO> getById(@PathVariable String username) {
        return ResponseEntity.ok(accountService.getById(username));
    }

    // 3. Tạo tài khoản - Chỉ ADMIN
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AccountDTO> create(@RequestBody Account account) {
        return ResponseEntity.ok(accountService.create(account));
    }

    // 4. Cập nhật - ADMIN hoặc Chính chủ
    @PutMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #username")
    public ResponseEntity<AccountDTO> update(@PathVariable String username, @RequestBody Account accountDetails) {
        return ResponseEntity.ok(accountService.update(username, accountDetails));
    }

    // 5. Xóa tài khoản (Xóa mềm) - Chỉ ADMIN
    @DeleteMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable String username) {
        accountService.delete(username);
        return ResponseEntity.ok(Map.of("message", "Đã xóa tài khoản " + username));
    }

    // ================== ENDPOINT CÔNG KHAI ==================

    @PostMapping("/public/forgot-password")
    public ResponseEntity<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        accountService.sendOtp(request.getEmail());
        return ResponseEntity.ok("Mã OTP đã được gửi đến email của bạn.");
    }

    @PostMapping("/public/reset-password")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        accountService.resetPassword(request.getEmail(), request.getOtp(), request.getNewPassword());
        return ResponseEntity.ok("Đặt lại mật khẩu thành công!");
    }
}