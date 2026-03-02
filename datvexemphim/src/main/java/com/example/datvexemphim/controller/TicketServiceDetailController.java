package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.BillResponseDTO;
import com.example.datvexemphim.dto.TicketServiceDetailDTO;
import com.example.datvexemphim.entity.TicketServiceDetail;
import com.example.datvexemphim.service.TicketServiceDetailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ticket-service-details")
@CrossOrigin("*")
public class TicketServiceDetailController {

    @Autowired
    private TicketServiceDetailService ticketServiceDetailService;

    /**
     * PUBLIC/USER/ADMIN: Xem danh sách bắp nước của một vé cụ thể.
     * Khách hàng dùng để xem lại lịch sử đặt món của họ.
     */
    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<TicketServiceDetail>> getDetailsByTicket(@PathVariable String ticketId) {
        List<TicketServiceDetail> details = ticketServiceDetailService.getDetailsByTicket(ticketId);
        return ResponseEntity.ok(details);
    }

    /**
     * USER/ADMIN: Thêm danh sách bắp nước vào vé.
     * Thường gọi ngay sau khi lưu vé thành công.
     */
    @PostMapping("/{ticketId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> addServicesToTicket(
            @PathVariable String ticketId,
            @Valid @RequestBody List<TicketServiceDetailDTO> dtos) {

        ticketServiceDetailService.saveTicketServices(ticketId, dtos);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Đã thêm danh sách bắp nước vào vé " + ticketId + " thành công!"));
    }

    @GetMapping("/bill/{ticketId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<BillResponseDTO> getFullBill(@PathVariable String ticketId) {
        return ResponseEntity.ok(ticketServiceDetailService.calculateFullBill(ticketId));
    }

    /**
     * ADMIN: Xóa hoặc quản lý nâng cao (nếu cần bổ sung sau)
     */
    @DeleteMapping("/ticket/{ticketId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> clearServicesFromTicket(@PathVariable String ticketId) {
        // Bạn có thể bổ sung phương thức deleteByTicketId trong Service nếu cần chức năng này
        return ResponseEntity.ok(Map.of("message", "Chức năng xóa dịch vụ của vé đang được phát triển"));
    }
}