package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.ChairDTO;
import com.example.datvexemphim.service.ChairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chair")
@CrossOrigin("*")
public class ChairController {

    @Autowired
    private ChairService chairService;

    // --- QUYỀN PUBLIC / USER ---

    /**
     * Lấy danh sách tất cả các ghế hiện có trong hệ thống
     */
    @GetMapping("")
    public ResponseEntity<List<ChairDTO>> getAllChairs() {
        return new ResponseEntity<>(chairService.findAll(), HttpStatus.OK);
    }

    // --- QUYỀN ADMIN ---

    /**
     * API dự phòng: Tự sinh 100 ghế cho một phòng cụ thể
     * (Trong trường hợp tạo phòng xong mà ghế bị lỗi hoặc muốn reset ghế của phòng đó)
     */
    @PostMapping("/admin/generate-for-room/{roomId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> generateChairsForRoom(@PathVariable Integer roomId) {
        chairService.generate100ChairsForRoom(roomId);
        return ResponseEntity.ok(Map.of("message", "Đã tạo 100 ghế mới cho phòng ID: " + roomId));
    }

    /**
     * API giải phóng các ghế đang bị "treo" (trạng thái giữ chỗ hết hạn)
     */
    @PostMapping("/admin/release-expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> releaseExpiredSeats() {
        chairService.releaseExpiredSeats();
        return ResponseEntity.ok(Map.of("message", "Đã giải phóng các ghế hết hạn giữ chỗ thành công!"));
    }

    /**
     * Cập nhật thông tin một ghế cụ thể
     */
    @PostMapping("/admin/save")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> saveChair(@RequestBody ChairDTO chairDTO) {
        chairService.save(chairDTO);
        return new ResponseEntity<>("Lưu thông tin ghế thành công!", HttpStatus.CREATED);
    }

    /**
     * Xóa mềm một ghế
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteChair(@PathVariable Integer id) {
        chairService.delete(id);
        return new ResponseEntity<>("Xóa ghế thành công!", HttpStatus.OK);
    }
}