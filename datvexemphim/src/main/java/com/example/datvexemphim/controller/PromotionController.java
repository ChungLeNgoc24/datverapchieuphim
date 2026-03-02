package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.PromotionDTO;
import com.example.datvexemphim.entity.Promotion;
import com.example.datvexemphim.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/promotions")
@CrossOrigin("*")
public class PromotionController {

    @Autowired
    private PromotionService promotionService;

    // PUBLIC: Ai cũng có thể xem danh sách khuyến mãi trên trang chủ
    @GetMapping
    public ResponseEntity<List<Promotion>> getAll() {
        return ResponseEntity.ok(promotionService.getAllActive());
    }

    // PUBLIC: Xem chi tiết một chương trình khuyến mãi
    @GetMapping("/{id}")
    public ResponseEntity<Promotion> getOne(@PathVariable Integer id) {
        return ResponseEntity.ok(promotionService.getById(id));
    }

    // CHỈ ADMIN: Thêm mới khuyến mãi
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Promotion> create(@Valid @RequestBody PromotionDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(promotionService.create(dto));
    }

    // CHỈ ADMIN: Cập nhật khuyến mãi
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Promotion> update(@PathVariable Integer id, @Valid @RequestBody PromotionDTO dto) {
        return ResponseEntity.ok(promotionService.update(id, dto));
    }

    // CHỈ ADMIN: Xóa khuyến mãi (Xóa mềm)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        promotionService.softDelete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa chương trình khuyến mãi thành công"));
    }
}