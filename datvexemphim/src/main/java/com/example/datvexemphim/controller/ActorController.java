package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.ActorRequest;
import com.example.datvexemphim.entity.Actor;
import com.example.datvexemphim.service.ActorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/actor")
@CrossOrigin("*")
public class ActorController {

    @Autowired
    private ActorService actorService;

    /**
     * PUBLIC: Xem danh sách diễn viên (dành cho người dùng xem thông tin phim)
     */
    @GetMapping
    public ResponseEntity<List<Actor>> getAll() {
        return ResponseEntity.ok(actorService.findAll());
    }

    /**
     * ADMIN: Thêm hoặc cập nhật diễn viên
     */
    @PostMapping("/admin/save")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> save(@Valid @RequestBody ActorRequest request) {
        actorService.save(request);
        return ResponseEntity.ok(Map.of("message", "Lưu thông tin diễn viên thành công"));
    }

    /**
     * ADMIN: Xóa diễn viên (Soft delete)
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        actorService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Xóa diễn viên thành công"));
    }
}