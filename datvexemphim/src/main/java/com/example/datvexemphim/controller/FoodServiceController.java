package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.FoodServiceDTO;
import com.example.datvexemphim.entity.FoodService;
import com.example.datvexemphim.service.FoodServiceItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/food-services")
@CrossOrigin("*")
public class FoodServiceController {

    @Autowired
    private FoodServiceItemService foodServiceItemService;

    // PUBLIC: Ai cũng có thể xem danh sách bắp nước
    @GetMapping
    public ResponseEntity<List<FoodService>> getAll() {
        return ResponseEntity.ok(foodServiceItemService.getAllActive());
    }

    // PUBLIC: Xem chi tiết một món
    @GetMapping("/{id}")
    public ResponseEntity<FoodService> getOne(@PathVariable Integer id) {
        return ResponseEntity.ok(foodServiceItemService.getById(id));
    }

    // ADMIN: Thêm mới (Sử dụng DTO và @Valid)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FoodService> create(@Valid @RequestBody FoodServiceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(foodServiceItemService.create(dto));
    }

    // ADMIN: Cập nhật (Chuyển logic vào Service để đảm bảo tính đóng gói)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FoodService> update(@PathVariable Integer id, @Valid @RequestBody FoodServiceDTO dto) {
        return ResponseEntity.ok(foodServiceItemService.update(id, dto));
    }

    // ADMIN: Xóa mềm
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        foodServiceItemService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa dịch vụ thành công"));
    }
}