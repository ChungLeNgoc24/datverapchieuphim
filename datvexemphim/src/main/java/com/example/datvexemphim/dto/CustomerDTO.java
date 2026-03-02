package com.example.datvexemphim.dto;

import lombok.*;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {
    private String id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String address;
    private Date birthday;
    private String cardId;
    private Boolean gender;

    // Chỉ trả về tên đăng nhập, không trả về password
    private String username;

    // Có thể thêm danh sách các quyền (Role) nếu cần hiển thị ở Frontend
    private java.util.Set<String> roles;
}