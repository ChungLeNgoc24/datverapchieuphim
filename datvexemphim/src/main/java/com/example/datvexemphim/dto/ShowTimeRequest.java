package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShowTimeRequest {
    private Integer id;

    @NotNull(message = "Ngày chiếu không được để trống")
    private LocalDateTime date;

    @NotBlank(message = "Giờ bắt đầu không được để trống")
    private String startTime;

    @NotBlank(message = "Giờ kết thúc không được để trống")
    private String endTime;

    @NotNull(message = "Phải chọn phim cho lịch chiếu")
    private Integer movieId;

    @NotNull(message = "Phải chọn phòng cho lịch chiếu")
    private Integer roomId;

    private Boolean soldOut = false;
}