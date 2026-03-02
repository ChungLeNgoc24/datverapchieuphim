package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.MovieType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieTypeRepository extends JpaRepository<MovieType, Integer> {

    // 1. Lấy tất cả thể loại chưa bị xóa (Dùng cho dropdown, checkbox ở giao diện thêm phim)
    List<MovieType> findAllByIsDeleteFalse();

    // 2. Lấy danh sách thể loại có phân trang (Dùng cho trang quản lý thể loại của Admin)
    Page<MovieType> findAllByIsDeleteFalse(Pageable pageable);

    // 3. Tìm kiếm thể loại theo tên (Dùng cho chức năng search trong bảng quản lý)
    Page<MovieType> findByNameContainingIgnoreCaseAndIsDeleteFalse(String name, Pageable pageable);

    // 4. Kiểm tra tên thể loại đã tồn tại chưa (Quan trọng: Tránh tạo trùng tên)
    boolean existsByNameIgnoreCaseAndIsDeleteFalse(String name);

    // 5. Tìm theo tên chính xác (Đảm bảo tìm thấy dữ liệu để liên kết)
    Optional<MovieType> findByNameIgnoreCaseAndIsDeleteFalse(String name);

    /**
     * FIX: Thêm phương thức này để xử lý lỗi đỏ trong MovieService
     * Spring Data JPA sẽ tự động tạo câu lệnh SQL: SELECT * FROM movie_type WHERE name = ?
     */
    Optional<MovieType> findByName(String name);
}