package com.example.datvexemphim.controller;

import com.example.datvexemphim.entity.Cinema;
import com.example.datvexemphim.service.CinemaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cinemas")
@CrossOrigin("*")
public class CinemaController {

    @Autowired
    private CinemaService cinemaService;

    // --- PHẦN CÔNG KHAI (USER & GUEST) ---
    // Mọi người đều có thể xem danh sách và chi tiết rạp

    @GetMapping
    public ResponseEntity<List<Cinema>> getAll() {
        return ResponseEntity.ok(cinemaService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cinema> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(cinemaService.getById(id));
    }

    // --- PHẦN QUẢN TRỊ (CHỈ ADMIN) ---
    // Chỉ Admin mới được thực hiện thay đổi dữ liệu

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@Valid @RequestBody Cinema cinema) {
        Cinema created = cinemaService.create(cinema);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Thêm rạp mới thành công", "data", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Integer id, @Valid @RequestBody Cinema details) {
        Cinema updated = cinemaService.update(id, details);
        return ResponseEntity.ok(Map.of("message", "Cập nhật rạp thành công", "data", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        cinemaService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa rạp thành công (Soft Delete)"));
    }
}