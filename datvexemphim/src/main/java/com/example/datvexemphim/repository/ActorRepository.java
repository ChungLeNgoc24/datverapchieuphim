package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Actor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActorRepository extends JpaRepository<Actor, Integer> {

    // Lấy danh sách diễn viên chưa bị xóa
    List<Actor> findAllByIsDeleteFalse();

    // Lấy danh sách phân trang cho quản lý Admin
    Page<Actor> findAllByIsDeleteFalse(Pageable pageable);

    // Kiểm tra trùng tên diễn viên (không phân biệt hoa thường)
    boolean existsByNameIgnoreCaseAndIsDeleteFalse(String name);

    /**
     * FIX: Phương thức này giải quyết lỗi đỏ trong MovieService
     * Giúp tìm kiếm diễn viên chính xác theo tên để tạo liên kết trong Database.
     */
    Optional<Actor> findByName(String name);

    // Tìm kiếm diễn viên theo tên không phân biệt hoa thường và chưa bị xóa
    Optional<Actor> findByNameIgnoreCaseAndIsDeleteFalse(String name);
}