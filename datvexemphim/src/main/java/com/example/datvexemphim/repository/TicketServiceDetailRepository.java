package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.TicketServiceDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketServiceDetailRepository extends JpaRepository<TicketServiceDetail, Integer> {

    // Tìm tất cả bắp nước của một vé cụ thể
    List<TicketServiceDetail> findByTicketId(String ticketId);

    // Xóa tất cả dịch vụ của một vé (dùng khi khách đổi ý trước khi thanh toán)
    void deleteByTicketId(String ticketId);
}