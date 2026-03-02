package com.example.datvexemphim.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @Builder
public class BillResponseDTO {
    private String ticketId;
    private Double seatPrice;       // Tiền ghế
    private Double foodTotalPrice;  // Tổng tiền bắp nước
    private Double finalTotal;      // Tổng cộng cuối cùng
    private List<FoodItemDTO> foods; // Danh sách món đã chọn

    @Getter @Setter @AllArgsConstructor
    public static class FoodItemDTO {
        private String foodName;
        private Integer quantity;
        private Double price;
    }
}