package com.example.datvexemphim.dto;

import lombok.*;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDTO {
    private String username;
    private String password; // Chỉ dùng khi nhận dữ liệu từ Request (Input)
    private Boolean isEnable;
    private Set<String> roleNames; // Chuyển danh sách Role Entity sang danh sách String cho gọn
}