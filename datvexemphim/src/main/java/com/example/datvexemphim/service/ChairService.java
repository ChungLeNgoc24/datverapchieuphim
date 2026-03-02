package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.ChairDTO;
import com.example.datvexemphim.entity.Chair;
import com.example.datvexemphim.entity.ChairRoom;
import com.example.datvexemphim.entity.ChairType;
import com.example.datvexemphim.entity.Room;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.ChairRepository;
import com.example.datvexemphim.repository.ChairRoomRepository;
import com.example.datvexemphim.repository.ChairTypeRepository;
import com.example.datvexemphim.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChairService {

    @Autowired
    private ChairRepository chairRepository;

    @Autowired
    private ChairTypeRepository chairTypeRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ChairRoomRepository chairRoomRepository;

    /**
     * LOGIC MỚI: Tự động sinh 100 ghế mới tinh cho một phòng cụ thể.
     * Không cần copy từ bảng mẫu, tạo phòng xong gọi hàm này là có ghế luôn.
     */
    @Transactional
    public void generate100ChairsForRoom(Integer roomId) {
        // 1. Kiểm tra phòng có tồn tại không
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new AppException("Phòng chiếu không tồn tại để tạo ghế!"));

        // 2. Lấy loại ghế từ DB (Phải đảm bảo SQL đã có NORMAL và VIP)
        ChairType normalType = chairTypeRepository.findByName("NORMAL")
                .orElseThrow(() -> new AppException("Lỗi: Chưa cấu hình loại ghế NORMAL trong DB!"));
        ChairType vipType = chairTypeRepository.findByName("VIP")
                .orElseThrow(() -> new AppException("Lỗi: Chưa cấu hình loại ghế VIP trong DB!"));

        List<ChairRoom> chairRooms = new ArrayList<>();

        // 3. Vòng lặp tạo 10 hàng (A-J), mỗi hàng 10 ghế (1-10)
        for (int r = 0; r < 10; r++) {
            String rowName = String.valueOf((char) ('A' + r));

            for (int c = 1; c <= 10; c++) {
                // TẠO MỚI THỰC THỂ CHAIR (Bảng chair)
                Chair chair = new Chair();
                chair.setName(rowName + c);
                chair.setIsDelete(false);

                // Phân loại VIP cho hàng D, E, F (index 3, 4, 5)
                if (r >= 3 && r <= 5) {
                    chair.setChairType(vipType);
                } else {
                    chair.setChairType(normalType);
                }

                // Lưu Chair trước để lấy ID
                chair = chairRepository.save(chair);

                // TẠO MỚI THỰC THỂ CHAIR_ROOM (Bảng trung gian kết nối với Room)
                ChairRoom chairRoom = ChairRoom.builder()
                        .room(room)
                        .chair(chair)
                        .status(0) // Mặc định là ghế trống
                        .isDelete(false)
                        .build();

                chairRooms.add(chairRoom);
            }
        }

        // 4. Lưu toàn bộ 100 bản ghi vào bảng chair_room
        chairRoomRepository.saveAll(chairRooms);
    }

    /**
     * Logic giải phóng ghế giữ chỗ hết hạn
     */
    @Transactional
    public void releaseExpiredSeats() {
        List<ChairRoom> expired = chairRoomRepository
                .findAllByStatusAndHoldTimeBefore(2, LocalDateTime.now());

        for (ChairRoom cr : expired) {
            chairRoomRepository.updateChairStatus(cr.getId(), 0, null);
        }
    }

    // --- Các hàm quản lý Chair đơn lẻ (nếu cần dùng) ---

    public List<ChairDTO> findAll() {
        return chairRepository.findAllByIsDeleteFalse().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void save(ChairDTO dto) {
        Chair chair = (dto.getId() != null)
                ? chairRepository.findById(dto.getId()).orElseThrow(() -> new AppException("Ghế không tồn tại"))
                : new Chair();

        chair.setName(dto.getName());
        chair.setIsDelete(false);

        if (dto.getChairTypeId() != null) {
            chair.setChairType(chairTypeRepository.findById(dto.getChairTypeId())
                    .orElseThrow(() -> new AppException("Loại ghế không tồn tại")));
        }
        chairRepository.save(chair);
    }

    @Transactional
    public void delete(Integer id) {
        Chair chair = chairRepository.findById(id).orElseThrow(() -> new AppException("Ghế không tồn tại"));
        chair.setIsDelete(true);
        chairRepository.save(chair);
    }

    private ChairDTO mapToDTO(Chair entity) {
        ChairDTO dto = new ChairDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setIsDelete(entity.getIsDelete());
        if (entity.getChairType() != null) {
            dto.setChairTypeId(entity.getChairType().getId());
            dto.setTypeName(entity.getChairType().getName());
        }
        return dto;
    }
}