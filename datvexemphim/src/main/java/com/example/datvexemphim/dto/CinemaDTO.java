package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CinemaDTO {
    private Integer id;

    @NotBlank(message = "Tên rạp không được để trống")
    private String name;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;

    private String image;

    @NotBlank(message = "Số điện thoại không được để trống")
    private String phoneNumber;
}