package com.example.datvexemphim.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForgotPasswordRequest {

    @NotBlank(message = "Vui lòng nhập email để khôi phục mật khẩu")
    @Email(message = "Định dạng email không hợp lệ")
    private String email;
}