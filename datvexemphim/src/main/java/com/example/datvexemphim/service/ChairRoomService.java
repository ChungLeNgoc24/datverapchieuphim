package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.ChairRoomDTO;
import com.example.datvexemphim.entity.Chair;
import com.example.datvexemphim.entity.Room;
import com.example.datvexemphim.entity.ChairRoom;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.ChairRepository;
import com.example.datvexemphim.repository.RoomRepository;
import com.example.datvexemphim.repository.ChairRoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChairRoomService {
    @Autowired
    private ChairRoomRepository chairRoomRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ChairRepository chairRepository;

    /**
     * Tự động tạo 100 ghế cho phòng bằng cách copy từ bảng Chair mẫu
     */
    @Transactional
    public void generateSeatsForRoom(Integer roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new AppException("Không tìm thấy phòng ID: " + roomId));

        // Lấy tất cả ghế mẫu (A1-J10) từ bảng Chair
        List<Chair> allChairs = chairRepository.findAllByIsDeleteFalse();
        if (allChairs.isEmpty()) {
            throw new AppException("Bảng Chair mẫu đang trống! Hãy tạo 100 ghế mẫu trước.");
        }

        List<ChairRoom> newSeats = allChairs.stream()
                .map(chair -> ChairRoom.builder()
                        .room(room)
                        .chair(chair)
                        .status(0) // 0: Trống
                        .isDelete(false)
                        .build())
                .collect(Collectors.toList());

        chairRoomRepository.saveAll(newSeats);
    }

    /**
     * Lấy sơ đồ ghế theo phòng và chuyển sang DTO
     */
    public List<ChairRoomDTO> getSeatsByRoom(Integer roomId) {
        // Giả sử repo có hàm tìm ghế theo roomId
        List<ChairRoom> seats = chairRoomRepository.findByRoomIdAndIsDeleteFalse(roomId);

        return seats.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Hàm Map chuẩn theo các trường trong ChairRoomDTO của bạn
     */
    public ChairRoomDTO mapToDTO(ChairRoom entity) {
        if (entity == null) return null;

        return ChairRoomDTO.builder()
                .id(entity.getId())
                .status(entity.getStatus())
                .holdTime(entity.getHoldTime())
                // Thông tin Room
                .roomId(entity.getRoom() != null ? entity.getRoom().getId() : null)
                .roomName(entity.getRoom() != null ? entity.getRoom().getName() : "N/A")
                // Thông tin Chair (Tên ghế: A1, A2...)
                .chairId(entity.getChair() != null ? entity.getChair().getId() : null)
                .chairName(entity.getChair() != null ? entity.getChair().getName() : "N/A")
                // Thông tin ChairType (VIP, Normal) - Truy xuất sâu qua bảng Chair
                .chairTypeName((entity.getChair() != null && entity.getChair().getChairType() != null)
                        ? entity.getChair().getChairType().getName() : "Thường")
                .build();
    }

    @Transactional
    public void updateStatus(Integer id, Integer status) {
        ChairRoom chairRoom = chairRoomRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy ghế ID: " + id));

        chairRoom.setStatus(status);
        if (status == 2) { // Giữ chỗ tạm thời
            chairRoom.setHoldTime(LocalDateTime.now().plusMinutes(15));
        } else {
            chairRoom.setHoldTime(null);
        }
        chairRoomRepository.save(chairRoom);
    }
}