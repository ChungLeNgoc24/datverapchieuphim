package com.example.datvexemphim.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RatingMovieDTO {

    @NotNull(message = "ID phim không được để trống")
    private Integer movieId;

    @NotNull(message = "Điểm đánh giá không được để trống")
    @Min(value = 1, message = "Điểm thấp nhất là 1")
    @Max(value = 5, message = "Điểm cao nhất là 5")
    private Double rating;

    // Username thường lấy từ token của người dùng đang đăng nhập
}