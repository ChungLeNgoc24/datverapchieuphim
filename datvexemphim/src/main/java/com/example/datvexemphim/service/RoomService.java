package com.example.datvexemphim.service;

import com.example.datvexemphim.entity.Room;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ChairService chairService; // Đổi sang ChairService để dùng hàm tự sinh 100 ghế

    public List<Room> getAllActive() {
        return roomRepository.findByIsDeleteFalse();
    }

    public Room getById(Integer id) {
        return roomRepository.findById(id)
                .filter(room -> !room.getIsDelete())
                .orElseThrow(() -> new AppException("Không tìm thấy phòng chiếu với ID: " + id));
    }

    public List<Room> getByCinema(Integer cinemaId) {
        return roomRepository.findByCinemaIdAndIsDeleteFalse(cinemaId);
    }

    /**
     * Logic: Tạo phòng xong tự động sinh 100 ghế (A1-J10) mới hoàn toàn cho phòng đó
     */
    @Transactional
    public Room create(Room room) {
        room.setId(null);
        room.setIsDelete(false);

        // 1. Lưu phòng trước để Hibernate cấp ID cho savedRoom
        Room savedRoom = roomRepository.save(room);

        // 2. Gọi hàm generate100ChairsForRoom từ ChairService
        // Hàm này sẽ chạy vòng lặp tạo 100 Chair và 100 ChairRoom gắn vào savedRoom
        chairService.generate100ChairsForRoom(savedRoom.getId());

        return savedRoom;
    }

    @Transactional
    public Room update(Integer id, Room details) {
        Room room = getById(id);
        room.setName(details.getName());
        room.setScreen(details.getScreen());

        if (details.getCinema() != null && details.getCinema().getId() != null) {
            room.setCinema(details.getCinema());
        }

        return roomRepository.save(room);
    }

    @Transactional
    public void delete(Integer id) {
        Room room = getById(id);
        room.setIsDelete(true);
        roomRepository.save(room);
    }
}