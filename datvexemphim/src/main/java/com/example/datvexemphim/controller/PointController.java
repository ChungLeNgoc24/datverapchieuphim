package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.PointDTO;
import com.example.datvexemphim.entity.Point;
import com.example.datvexemphim.service.PointService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
@CrossOrigin("*")
public class PointController {

    @Autowired
    private PointService pointService;

    /**
     * USER: Xem lịch sử điểm của chính mình
     * ADMIN: Có thể xem của bất kỳ ai (nếu truyền customerId)
     */
    @GetMapping("/history/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or #customerId == authentication.name")
    public ResponseEntity<List<Point>> getMyHistory(@PathVariable String customerId) {
        return ResponseEntity.ok(pointService.getHistoryByCustomer(customerId));
    }

    /**
     * Xem tổng điểm hiện tại
     */
    @GetMapping("/total/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or #customerId == authentication.name")
    public ResponseEntity<?> getTotal(@PathVariable String customerId) {
        return ResponseEntity.ok(Map.of(
                "customerId", customerId,
                "totalPoint", pointService.getCurrentTotalPoint(customerId)
        ));
    }

    /**
     * CHỈ ADMIN: Cộng hoặc trừ điểm thủ công cho khách
     */
    @PostMapping("/admin/adjust")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Point> adjustPoint(@Valid @RequestBody PointDTO dto) {
        return ResponseEntity.ok(pointService.addPoint(dto));
    }
}