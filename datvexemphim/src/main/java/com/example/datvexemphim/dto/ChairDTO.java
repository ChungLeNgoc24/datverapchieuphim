package com.example.datvexemphim.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder // Thêm dòng này để sửa lỗi "Cannot resolve method builder"
public class ChairDTO {
    private Integer id;
    private String name;
    private Boolean isDelete;

    // Để Admin gửi ID loại ghế lên khi Create/Update
    private Integer chairTypeId;

    // Để trả về tên loại ghế hiển thị lên giao diện (Ví dụ: "VIP", "Thường")
    private String typeName;
}