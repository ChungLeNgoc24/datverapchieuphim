package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.PositionDTO; // Import DTO
import com.example.datvexemphim.service.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/positions")
@CrossOrigin("*")
@PreAuthorize("hasRole('ADMIN')") // Chỉ ADMIN mới có quyền quản lý danh mục này
public class PositionController {

    @Autowired
    private PositionService positionService;

    // Trả về danh sách DTO (đã ẩn trường is_delete)
    @GetMapping
    public ResponseEntity<List<PositionDTO>> listAll() {
        return ResponseEntity.ok(positionService.getAllActive());
    }

    // Nhận DTO từ request body
    @PostMapping
    public ResponseEntity<PositionDTO> create(@RequestBody PositionDTO positionDTO) {
        return ResponseEntity.ok(positionService.save(positionDTO));
    }

    // Cập nhật thông qua DTO
    @PutMapping("/{id}")
    public ResponseEntity<PositionDTO> update(@PathVariable Integer id, @RequestBody PositionDTO positionDTO) {
        return ResponseEntity.ok(positionService.update(id, positionDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        positionService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa chức vụ thành công"));
    }
}