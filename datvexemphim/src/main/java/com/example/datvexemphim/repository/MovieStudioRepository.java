package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.MovieStudio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieStudioRepository extends JpaRepository<MovieStudio, Integer> {

    // Lấy danh sách hãng phim chưa bị xóa để hiển thị (nếu cần)
    List<MovieStudio> findAllByIsDeleteFalse();

    // Kiểm tra tồn tại theo tên (không phân biệt hoa thường) để tránh tạo trùng "Marvel" và "marvel"
    boolean existsByNameIgnoreCaseAndIsDeleteFalse(String name);

    /**
     * FIX: Tìm kiếm theo tên để MovieService lấy ID liên kết với Movie.
     * Sử dụng IgnoreCase để đảm bảo tính chính xác khi người dùng nhập liệu thủ công.
     */
    Optional<MovieStudio> findByNameIgnoreCaseAndIsDeleteFalse(String name);

    // Giữ lại hàm cơ bản này nếu Service của bạn đang gọi tên cũ
    Optional<MovieStudio> findByName(String name);
}