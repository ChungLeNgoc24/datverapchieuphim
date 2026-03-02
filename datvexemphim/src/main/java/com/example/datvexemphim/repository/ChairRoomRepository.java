package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.ChairRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChairRoomRepository extends JpaRepository<ChairRoom, Integer> {

    // 1. Lấy danh sách ghế theo phòng (Cơ bản)
    List<ChairRoom> findByRoomIdAndIsDeleteFalse(Integer roomId);

    // 2. Lấy sơ đồ ghế và SẮP XẾP (Theo tên ghế ở bảng Chair)
    // Vì rowChar và number nằm ở bảng Chair, ta phải gọi qua thuộc tính liên kết
    @Query("SELECT cr FROM ChairRoom cr JOIN cr.chair c " +
            "WHERE cr.room.id = :roomId AND cr.isDelete = false " +
            "ORDER BY c.name ASC")
    List<ChairRoom> findRoomMapOrderByChairName(@Param("roomId") Integer roomId);

    // 3. Update status và holdTime
    @Modifying
    @Query("UPDATE ChairRoom cr SET cr.status = :status, cr.holdTime = :holdTime WHERE cr.id = :id")
    void updateChairStatus(@Param("id") Integer id,
                           @Param("status") Integer status,
                           @Param("holdTime") LocalDateTime holdTime);

    // 4. Tìm các ghế đã hết hạn giữ chỗ (status = 2 và holdTime < hiện tại)
    List<ChairRoom> findAllByStatusAndHoldTimeBefore(Integer status, LocalDateTime limit);


}