package com.example.datvexemphim.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

@Data
public class CustomerRequest {

    private String id;

    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Định dạng email không hợp lệ")
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)(\\d{9,10})$", message = "Số điện thoại không đúng định dạng")
    private String phoneNumber;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;

    // Quan trọng: Thêm format để nhận data từ React <input type="date">
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthday;

    @NotBlank(message = "Số CMND/CCCD không được để trống")
    private String cardId;

    private Boolean gender;

    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 5, message = "Tên đăng nhập tối thiểu 5 ký tự")
    private String username;

    // THÊM TRƯỜNG NÀY ĐỂ NHẬN PASS TỪ FRONTEND
    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;
}