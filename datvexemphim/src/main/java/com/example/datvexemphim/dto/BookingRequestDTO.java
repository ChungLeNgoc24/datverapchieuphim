package com.example.datvexemphim.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequestDTO { // Đổi tên từ TicketRequestDTO sang BookingRequestDTO

    @NotNull(message = "Vui lòng chọn suất chiếu")
    private Integer showtimeId;

    @NotBlank(message = "Thiếu thông tin khách hàng")
    private String customerId;

    @NotEmpty(message = "Vui lòng chọn ít nhất một ghế ngồi")
    private List<Integer> chairRoomIds; // Danh sách ID ghế để tạo nhiều Ticket

    @NotNull(message = "Thiếu tổng tiền thanh toán")
    @Positive(message = "Tổng tiền phải lớn hơn 0")
    private Double totalPrice;

    @NotBlank(message = "Vui lòng chọn hình thức thanh toán")
    @Pattern(regexp = "^(MOMO|VNPAY|CASH|POINT)$",
            message = "Phương thức thanh toán không hợp lệ")
    private String paymentMethod;

    // QUAN TRỌNG: Lưu mã giao dịch từ VNPAY để đối soát
    private String transactionId;

    @Size(max = 255, message = "Ghi chú không được quá 255 ký tự")
    private String note;
}