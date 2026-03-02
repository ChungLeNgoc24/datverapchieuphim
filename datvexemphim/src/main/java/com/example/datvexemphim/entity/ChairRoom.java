package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chair_room")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChairRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Trạng thái ghế:
     * 0: Trống (Available)
     * 1: Đã đặt (Booked)
     * 2: Đang giữ chỗ (Hold - tạm thời)
     */
    @Column(name = "status", columnDefinition = "INT DEFAULT 0")
    private Integer status = 0;

    @ManyToOne(fetch = FetchType.EAGER) // Eager để lấy thông tin ghế (tên, loại) đi kèm luôn
    @JoinColumn(name = "chair_id")
    private Chair chair;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @Column(name = "hold_time")
    private LocalDateTime holdTime;
}