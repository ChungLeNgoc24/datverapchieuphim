package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ticket")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {
    @Id
    private String id; // Mã vé (Ví dụ: TK-123456)

    private Double price;

    /**
     * Trạng thái vé:
     * 0: Chờ thanh toán (Pending)
     * 1: Đã xác nhận (Confirmed) - Lúc này ChairRoom.status phải là 1
     * 2: Đã hủy (Cancelled)
     */
    private Integer status;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    // Liên kết đến đơn hàng tổng
    @ManyToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;

    // Liên kết đến vị trí ghế cụ thể trong phòng
    @ManyToOne
    @JoinColumn(name = "chair_room_id")
    private ChairRoom chairRoom;

    @ManyToOne
    @JoinColumn(name = "showtime_id")
    private ShowTime showTime;
}