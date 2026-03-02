package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieTypeRequest {

    private Integer id;

    @NotBlank(message = "Tên thể loại phim không được để trống")
    @Size(max = 255, message = "Tên thể loại không được vượt quá 255 ký tự")
    private String name;

    // Sử dụng Builder.Default để khi dùng .builder() nó không bị null
    @Builder.Default
    private Boolean isDelete = false;
}