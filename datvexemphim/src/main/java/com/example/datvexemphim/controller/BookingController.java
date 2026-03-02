package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.BookingRequestDTO;
import com.example.datvexemphim.entity.Booking;
import com.example.datvexemphim.entity.Ticket;
import com.example.datvexemphim.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin("*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    /**
     * API Xác nhận thanh toán và Chốt vé
     * Sử dụng hasAnyRole: Spring tự động tìm 'ROLE_CUSTOMER' hoặc 'ROLE_ADMIN' trong Token
     */
    @PostMapping("/confirm")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> confirmBooking(@Valid @RequestBody BookingRequestDTO dto) {
        Booking booking = bookingService.confirmBooking(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Đặt vé và thanh toán thành công!",
                "bookingId", booking.getId(),
                "transactionId", booking.getTransactionId(),
                "totalPrice", booking.getTotalPrice()
        ));
    }

    /**
     * API Giữ ghế tạm thời
     */
    @PostMapping("/hold")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<?> holdSeats(@Valid @RequestBody BookingRequestDTO dto) {
        bookingService.holdSeats(dto);
        return ResponseEntity.ok(Map.of(
                "message", "Đã giữ ghế tạm thời thành công!",
                "expiresIn", "10 minutes"
        ));
    }

    /**
     * API Lấy lịch sử đặt vé
     */
    @GetMapping("/history/{customerId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<List<Ticket>> getHistory(@PathVariable String customerId) {
        List<Ticket> history = bookingService.getTicketsByCustomer(customerId);
        return ResponseEntity.ok(history);
    }

    /**
     * ADMIN: Hủy đơn hàng
     */
    @PutMapping("/admin/cancel/{ticketId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> cancelTicket(@PathVariable String ticketId) {
        bookingService.cancelTicket(ticketId);
        return ResponseEntity.ok(Map.of("message", "Đã hủy vé mã: " + ticketId + " và giải phóng ghế."));
    }
}