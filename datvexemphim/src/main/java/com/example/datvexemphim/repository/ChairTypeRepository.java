package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.ChairType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ChairTypeRepository extends JpaRepository<ChairType, Integer> {
    // Thêm để kiểm tra trùng tên khi tạo hoặc cập nhật
    Optional<ChairType> findByName(String name);
}