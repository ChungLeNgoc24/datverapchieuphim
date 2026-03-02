package com.example.datvexemphim.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;

@Data
public class EmployeeRequest {
    // ID có thể tự sinh nên không nhất thiết phải @NotBlank
    private String id;

    @NotBlank(message = "Họ tên nhân viên không được để trống")
    private String fullName;

    @NotNull(message = "Ngày sinh không được để trống")
    private Date birthday;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;

    @NotBlank(message = "Số CMND/CCCD không được để trống")
    private String cardId;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Định dạng email không hợp lệ")
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)(\\d{9,10})$", message = "Số điện thoại không đúng định dạng")
    private String phoneNumber;

    private String image;

    @NotNull(message = "Giới tính không được để trống")
    private Boolean gender;

    // Thông tin tài khoản
    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 5, message = "Tên đăng nhập phải từ 5 ký tự trở lên")
    private String username;

    @NotNull(message = "Vui lòng chọn chức vụ cho nhân viên")
    private Integer positionId;

    // Thêm trường mật khẩu
    private String password;

    private Boolean isActivated;
}