package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PointDTO {

    @NotNull(message = "Số điểm không được để trống")
    private Integer point;

    private String description;

    @NotNull(message = "ID khách hàng không được để trống")
    private String customerId;
}