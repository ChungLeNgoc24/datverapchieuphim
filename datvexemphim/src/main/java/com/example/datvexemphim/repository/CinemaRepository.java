package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Cinema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CinemaRepository extends JpaRepository<Cinema, Integer> {

    // 1. Lấy danh sách rạp chưa bị xóa (Đúng như bạn đã viết)
    List<Cinema> findByIsDeleteFalse();

    // 2. Tìm chi tiết 1 rạp theo ID và phải chưa bị xóa
    Optional<Cinema> findByIdAndIsDeleteFalse(Integer id);

    // 3. Tìm kiếm rạp theo tên (Dùng cho chức năng tìm kiếm rạp ở phía Client)
    List<Cinema> findByNameContainingAndIsDeleteFalse(String name);

    // 4. Tìm theo địa chỉ (Ví dụ: Tìm rạp ở "Hà Nội")
    List<Cinema> findByAddressContainingAndIsDeleteFalse(String address);
}