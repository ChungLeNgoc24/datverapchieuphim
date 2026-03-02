package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Integer> {

    // Lấy tất cả khuyến mãi chưa bị xóa
    List<Promotion> findAllByIsDeleteFalse();
}