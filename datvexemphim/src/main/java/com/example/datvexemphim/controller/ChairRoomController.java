package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.ChairRoomDTO;
import com.example.datvexemphim.service.ChairRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chair-rooms")
@CrossOrigin("*")
public class ChairRoomController {

    @Autowired
    private ChairRoomService chairRoomService;

    // ADMIN: Khởi tạo sơ đồ ghế
    @PostMapping("/admin/generate/{roomId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> generate(@PathVariable Integer roomId) {
        chairRoomService.generateSeatsForRoom(roomId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Khởi tạo sơ đồ ghế thành công cho phòng: " + roomId));
    }

    // ADMIN: Cập nhật trạng thái ghế
    @PatchMapping("/admin/update-status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        chairRoomService.updateStatus(id, status);
        return ResponseEntity.ok(Map.of("message", "Cập nhật trạng thái ghế thành công"));
    }

    // PUBLIC/USER: Lấy sơ đồ ghế theo phòng
    @GetMapping("/public/room/{roomId}")
    public ResponseEntity<List<ChairRoomDTO>> getByRoom(@PathVariable Integer roomId) {
        // Gọi Service lấy về danh sách DTO thay vì xử lý stream tại Controller
        List<ChairRoomDTO> dtos = chairRoomService.getSeatsByRoom(roomId);
        return ResponseEntity.ok(dtos);
    }
}