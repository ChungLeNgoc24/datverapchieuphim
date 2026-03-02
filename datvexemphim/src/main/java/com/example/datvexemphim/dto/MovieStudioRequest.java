package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieStudioRequest {
    private Integer id;

    @NotBlank(message = "Tên hãng phim không được để trống")
    @Size(max = 255, message = "Tên hãng phim không quá 255 ký tự")
    private String name;

    private Boolean isDelete = false;
}