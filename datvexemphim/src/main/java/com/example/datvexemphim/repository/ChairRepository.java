package com.example.datvexemphim.repository;

import com.example.datvexemphim.dto.ChairDTO;
import com.example.datvexemphim.entity.Chair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChairRepository extends JpaRepository<Chair, Integer> {
    // Chỉ cần thế này, JPA sẽ lấy toàn bộ Entity Chair kèm theo ChairType
    List<Chair> findAllByIsDeleteFalse();
}
