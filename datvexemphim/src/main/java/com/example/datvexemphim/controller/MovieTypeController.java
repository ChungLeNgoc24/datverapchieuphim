package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.MovieTypeRequest; // Sử dụng class Request/DTO bạn đã fix
import com.example.datvexemphim.entity.MovieType;
import com.example.datvexemphim.service.MovieTypeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movie-type")
@CrossOrigin("*")
public class MovieTypeController {

    @Autowired
    private MovieTypeService movieTypeService;

    /**
     * PUBLIC/USER: Bất kỳ ai cũng có thể xem danh sách thể loại để lọc phim.
     * Trả về List<MovieType> trực tiếp hoặc MovieTypeDTO tùy theo logic Service.
     */
    @GetMapping
    public ResponseEntity<List<MovieType>> getAll() {
        return ResponseEntity.ok(movieTypeService.findAll());
    }

    /**
     * ADMIN: Thêm hoặc cập nhật thể loại.
     * Sử dụng @Valid để kích hoạt validation trong MovieTypeRequest.
     * Sử dụng @PreAuthorize để chặn những người không phải ADMIN.
     */
    @PostMapping("/admin/save")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> save(@Valid @RequestBody MovieTypeRequest request) {
        movieTypeService.save(request);
        return ResponseEntity.ok(Map.of("message", "Lưu thể loại phim thành công"));
    }

    /**
     * ADMIN: Xóa thể loại (Soft delete thực hiện trong Service).
     * Endpoint tách biệt dành cho quyền Admin.
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        movieTypeService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Xóa thể loại thành công"));
    }
}