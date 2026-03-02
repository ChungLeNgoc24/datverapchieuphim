package com.example.datvexemphim.controller;

import com.example.datvexemphim.entity.Room;
import com.example.datvexemphim.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin("*")
public class RoomController {

    @Autowired
    private RoomService roomService;

    // --- QUYỀN TRUY CẬP CÔNG KHAI (USER/GUEST) ---

    @GetMapping
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(roomService.getAllActive());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(roomService.getById(id));
    }

    @GetMapping("/cinema/{cinemaId}")
    public ResponseEntity<List<Room>> getRoomsByCinema(@PathVariable Integer cinemaId) {
        return ResponseEntity.ok(roomService.getByCinema(cinemaId));
    }

    // --- QUYỀN QUẢN TRỊ (CHỈ ADMIN) ---

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createRoom(@Valid @RequestBody Room room) {
        Room createdRoom = roomService.create(room);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Thêm phòng chiếu thành công", "data", createdRoom));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRoom(@PathVariable Integer id, @Valid @RequestBody Room roomDetails) {
        Room updatedRoom = roomService.update(id, roomDetails);
        return ResponseEntity.ok(Map.of("message", "Cập nhật phòng chiếu thành công", "data", updatedRoom));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRoom(@PathVariable Integer id) {
        roomService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa phòng chiếu thành công"));
    }
}