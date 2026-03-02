package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {

    // Lấy toàn bộ phòng chưa bị xóa (Dùng cho trang quản trị chung)
    List<Room> findByIsDeleteFalse();

    // Lấy danh sách phòng theo từng rạp (Dùng khi chọn rạp rồi mới chọn phòng)
    List<Room> findByCinemaIdAndIsDeleteFalse(Integer cinemaId);
}