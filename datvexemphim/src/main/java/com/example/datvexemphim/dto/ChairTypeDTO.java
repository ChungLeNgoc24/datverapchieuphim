package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChairTypeDTO {
    private Integer id;

    @NotBlank(message = "Tên loại ghế không được để trống")
    private String name;
}