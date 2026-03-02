package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PromotionDTO {

    @NotBlank(message = "Tên khuyến mãi không được để trống")
    private String name;

    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;

    private String content;
    private String description;
    private String conditionPromotion;
    private String image;
    private String location;
    private String time;
}