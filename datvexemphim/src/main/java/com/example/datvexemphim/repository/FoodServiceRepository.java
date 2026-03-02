package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.FoodService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodServiceRepository extends JpaRepository<FoodService, Integer> {

    // Lấy tất cả dịch vụ chưa bị xóa
    List<FoodService> findAllByIsDeleteFalse();

    // Tìm kiếm theo tên (nếu cần cho chức năng search)
    List<FoodService> findByNameContainingIgnoreCaseAndIsDeleteFalse(String name);
}