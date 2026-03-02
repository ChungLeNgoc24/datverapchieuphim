package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointRepository extends JpaRepository<Point, Integer> {

    // Tìm lịch sử điểm của 1 khách hàng
    List<Point> findByCustomerIdAndIsDeleteFalseOrderByDateDesc(String customerId);

    // Tính tổng điểm hiện tại của khách hàng
    @Query("SELECT SUM(p.point) FROM Point p WHERE p.customer.id = :customerId AND p.isDelete = false")
    Integer getTotalPointByCustomerId(@Param("customerId") String customerId);
}