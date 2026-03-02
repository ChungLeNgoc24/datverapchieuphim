package com.example.datvexemphim.controller;

import com.example.datvexemphim.config.CustomUserDetails;
import com.example.datvexemphim.config.JwtTokenProvider;
import com.example.datvexemphim.dto.LoginRequest;
import com.example.datvexemphim.entity.Account;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
@CrossOrigin("*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        // 1. Xác thực người dùng qua Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // 2. Lưu thông tin xác thực vào Security Context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Ép kiểu về CustomUserDetails để truy cập dữ liệu thực thể Account
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = userDetails.getAccount(); // Đảm bảo CustomUserDetails có hàm getAccount()

        // 4. Tạo JWT Token
        String jwt = tokenProvider.generateToken(authentication);

        // 5. Đóng gói Response trả về cho Frontend
        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", jwt);
        response.put("tokenType", "Bearer");
        response.put("username", account.getUsername());

        // QUAN TRỌNG: Lấy ID từ bảng Customer thay vì lấy Username
        // Điều này giúp Backend tìm thấy khách hàng trong bảng 'customer' bằng Primary Key (id)
        if (account.getCustomer() != null) {
            response.put("id", account.getCustomer().getId()); // Ví dụ: "664c54aa-7"
        } else {
            // Trường hợp tài khoản admin/nhân viên không có trong bảng customer
            response.put("id", null);
        }

        // Chuyển đổi Authorities thành danh sách Roles (chuỗi)
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        response.put("roles", roles);

        return ResponseEntity.ok(response);
    }
}