package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Director;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DirectorRepository extends JpaRepository<Director, Integer> {

    // Lấy danh sách cho người dùng xem
    List<Director> findAllByIsDeleteFalse();

    // Lấy danh sách phân trang cho Admin quản lý
    Page<Director> findAllByIsDeleteFalse(Pageable pageable);

    // Tìm kiếm đạo diễn theo từ khóa
    Page<Director> findByNameContainingIgnoreCaseAndIsDeleteFalse(String name, Pageable pageable);

    // Kiểm tra trùng tên đạo diễn
    boolean existsByNameIgnoreCaseAndIsDeleteFalse(String name);

    /**
     * FIX: Phương thức này giải quyết lỗi đỏ trong MovieService
     * Giúp tìm kiếm đạo diễn chính xác theo tên để tạo liên kết trong DB.
     */
    Optional<Director> findByName(String name);

    // Tìm kiếm không phân biệt hoa thường và chưa bị xóa (An toàn hơn cho logic nghiệp vụ)
    Optional<Director> findByNameIgnoreCaseAndIsDeleteFalse(String name);
}