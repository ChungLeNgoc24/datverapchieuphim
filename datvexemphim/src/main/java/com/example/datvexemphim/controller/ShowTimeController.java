    package com.example.datvexemphim.controller;

    import com.example.datvexemphim.dto.ShowTimeRequest;
    import com.example.datvexemphim.entity.ShowTime;
    import com.example.datvexemphim.service.ShowTimeService;
    import jakarta.validation.Valid;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.data.domain.Page;
    import org.springframework.data.domain.PageRequest;
    import org.springframework.data.domain.Pageable;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.access.prepost.PreAuthorize;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;
    import java.util.Map;

    @RestController
    @RequestMapping("/api/show_times")
    @CrossOrigin("*")
    public class ShowTimeController { // Đã sửa tên class cho đúng chuẩn PascalCase

        @Autowired
        private ShowTimeService showTimeService;

        // --- PUBLIC ACCESS (Dành cho khách hàng xem) ---

        // 1. Lấy tất cả suất chiếu (Phân trang)
        @GetMapping
        public ResponseEntity<Page<ShowTime>> getAll(
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size) {
            Pageable pageable = PageRequest.of(page, size);
            return ResponseEntity.ok(showTimeService.getAll(pageable));
        }

        // 2. Lấy chi tiết 1 suất chiếu (Để chọn ghế)
        @GetMapping("/{id}")
        public ResponseEntity<ShowTime> getById(@PathVariable Integer id) {
            return ResponseEntity.ok(showTimeService.getById(id));
        }

        // 3. Lấy suất chiếu theo phim
        @GetMapping("/movies/{movieId}")
        public ResponseEntity<List<ShowTime>> getByMovie(@PathVariable Integer movieId) {
            return ResponseEntity.ok(showTimeService.getByMovie(movieId));
        }

        // --- ADMIN ACCESS (Dành cho quản trị viên) ---

        // 4. Tạo mới suất chiếu
        @PostMapping("/admin/save")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<?> create(@Valid @RequestBody ShowTimeRequest request) {
            showTimeService.save(request);
            return ResponseEntity.ok(Map.of("message", "Thêm mới lịch chiếu thành công"));
        }

        // 5. Cập nhật suất chiếu
        @PutMapping("/admin/{id}")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<?> update(@PathVariable Integer id, @Valid @RequestBody ShowTimeRequest request) {
            request.setId(id);
            showTimeService.save(request);
            return ResponseEntity.ok(Map.of("message", "Cập nhật lịch chiếu thành công"));
        }

        // 6. Xóa suất chiếu (Soft Delete)
        @DeleteMapping("/admin/{id}")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<?> delete(@PathVariable Integer id) {
            showTimeService.delete(id);
            return ResponseEntity.ok(Map.of("message", "Đã xóa lịch chiếu thành công"));
        }
    }