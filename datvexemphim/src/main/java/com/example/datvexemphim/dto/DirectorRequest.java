package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DirectorRequest {
    private Integer id;

    @NotBlank(message = "Tên đạo diễn không được để trống")
    @Size(max = 255, message = "Tên đạo diễn không được vượt quá 255 ký tự")
    private String name;

    private Boolean isDelete = false;
}