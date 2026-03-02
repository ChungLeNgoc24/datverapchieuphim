package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.RatingMovieDTO;
import com.example.datvexemphim.entity.RatingMovie;
import com.example.datvexemphim.service.RatingMovieService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin("*")
public class RatingMovieController {

    @Autowired
    private RatingMovieService ratingService;

    // PUBLIC: Xem danh sách đánh giá của một bộ phim
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<RatingMovie>> getRatings(@PathVariable Integer movieId) {
        return ResponseEntity.ok(ratingService.getRatingsByMovie(movieId));
    }

    // PUBLIC: Lấy điểm trung bình của phim (để hiện sao trên UI)
    @GetMapping("/movie/{movieId}/average")
    public ResponseEntity<?> getAverage(@PathVariable Integer movieId) {
        return ResponseEntity.ok(Map.of("averageRating", ratingService.getAverageRating(movieId)));
    }

    // USER: Gửi đánh giá mới
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<RatingMovie> createRating(@Valid @RequestBody RatingMovieDTO dto, Authentication auth) {
        // Lấy username từ người dùng đang đăng nhập
        String username = auth.getName();
        return ResponseEntity.ok(ratingService.addRating(dto, username));
    }

    // ADMIN: Xóa đánh giá (nếu chứa ngôn từ không phù hợp)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRating(@PathVariable Integer id) {
        ratingService.softDelete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa đánh giá thành công"));
    }
}