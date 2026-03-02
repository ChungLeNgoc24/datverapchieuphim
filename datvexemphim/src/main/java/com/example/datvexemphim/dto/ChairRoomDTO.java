package com.example.datvexemphim.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder // Bắt buộc phải có để dùng ChairRoomDTO.builder() trong Service
public class ChairRoomDTO {
    private Integer id;
    private Integer status;
    private LocalDateTime holdTime;

    // Thông tin lấy từ bảng Room thông qua room_id
    private Integer roomId;
    private String roomName;

    // Thông tin lấy từ bảng Chair thông qua chair_id
    private Integer chairId;
    private String chairName;     // VD: "A1"

    // Thông tin lấy từ bảng ChairType thông qua chair -> chair_type_id
    private String chairTypeName; // VD: "VIP"
}