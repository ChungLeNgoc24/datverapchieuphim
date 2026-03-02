package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.MovieStudioRequest;
import com.example.datvexemphim.entity.MovieStudio;
import com.example.datvexemphim.service.MovieStudioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movie-studio")
@CrossOrigin("*")
public class MovieStudioController {

    @Autowired
    private MovieStudioService movieStudioService;

    /**
     * PUBLIC: Xem danh sách hãng phim
     */
    @GetMapping
    public ResponseEntity<List<MovieStudio>> getAll() {
        return ResponseEntity.ok(movieStudioService.findAll());
    }

    /**
     * ADMIN: Thêm hoặc cập nhật hãng phim
     */
    @PostMapping("/admin/save")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> save(@Valid @RequestBody MovieStudioRequest request) {
        movieStudioService.save(request);
        return ResponseEntity.ok(Map.of("message", "Lưu thông tin hãng phim thành công"));
    }

    /**
     * ADMIN: Xóa hãng phim (Soft delete)
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        movieStudioService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Xóa hãng phim thành công"));
    }
}