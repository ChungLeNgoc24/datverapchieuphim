package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.MovieRequest;
import com.example.datvexemphim.entity.Movie;
import com.example.datvexemphim.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movies")
@CrossOrigin("*")
public class MovieController {

    @Autowired
    private MovieService movieService;

    /**
     * PUBLIC: Xem danh sách phim
     */
    @GetMapping
    public ResponseEntity<List<Movie>> list() {
        return ResponseEntity.ok(movieService.getAll());
    }

    /**
     * FIX: Lấy chi tiết một bộ phim theo ID (Dành cho trang MovieDetail)
     * Đây là hàm bạn đang thiếu dẫn đến lỗi 404/500
     */
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(movieService.getById(id));
    }

    /**
     * ADMIN: Xem danh sách phim (quản trị)
     */
    @GetMapping("/admin/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Movie>> getAdminMovies() {
        return ResponseEntity.ok(movieService.getAll());
    }

    /**
     * ADMIN: Thêm mới phim
     */
    @PostMapping("/admin/save")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@Valid @RequestBody MovieRequest request) {
        movieService.create(request);
        return ResponseEntity.ok(Map.of("message", "Thêm mới phim thành công"));
    }

    /**
     * ADMIN: Cập nhật phim
     */
    @PutMapping("/admin/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Integer id, @Valid @RequestBody MovieRequest request) {
        movieService.update(id, request);
        return ResponseEntity.ok(Map.of("message", "Cập nhật dữ liệu phim thành công"));
    }

    /**
     * ADMIN: Xóa phim (Soft delete)
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        movieService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã chuyển trạng thái phim sang đã xóa"));
    }
}