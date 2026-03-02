package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActorRequest {
    private Integer id;

    @NotBlank(message = "Tên diễn viên không được để trống")
    @Size(max = 255, message = "Tên diễn viên không quá 255 ký tự")
    private String name;

    private Boolean isDelete = false;
}