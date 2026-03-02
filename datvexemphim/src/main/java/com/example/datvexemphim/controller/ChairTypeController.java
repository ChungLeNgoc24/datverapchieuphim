package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.ChairTypeDTO;
import com.example.datvexemphim.service.ChairTypeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class ChairTypeController {

    @Autowired
    private ChairTypeService chairTypeService;

    // --- CÔNG KHAI (USER & GUEST) ---
    // FE lấy danh sách để hiển thị chú thích (VIP: Đỏ, Thường: Xanh)
    @GetMapping("/public/chair-types")
    public ResponseEntity<List<ChairTypeDTO>> getAll() {
        return ResponseEntity.ok(chairTypeService.findAll());
    }

    @GetMapping("/public/chair-types/{id}")
    public ResponseEntity<ChairTypeDTO> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(chairTypeService.findById(id));
    }

    // --- QUẢN TRỊ (CHỈ ADMIN) ---
    // Thêm mới hoặc Cập nhật loại ghế
    @PostMapping("/admin/chair-types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> save(@Valid @RequestBody ChairTypeDTO request) {
        chairTypeService.save(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(Map.of("message", "Lưu thông tin loại ghế thành công"));
    }

    @DeleteMapping("/admin/chair-types/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        chairTypeService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Xóa loại ghế thành công"));
    }
}