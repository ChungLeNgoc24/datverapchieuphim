package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.DirectorRequest;
import com.example.datvexemphim.entity.Director;
import com.example.datvexemphim.service.DirectorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/director")
@CrossOrigin("*")
public class DirectorController {

    @Autowired
    private DirectorService directorService;

    /**
     * PUBLIC/USER: Bất kỳ ai cũng có thể xem danh sách đạo diễn (để xem thông tin phim)
     */
    @GetMapping
    public ResponseEntity<List<Director>> list() {
        return ResponseEntity.ok(directorService.findAll());
    }

    /**
     * ADMIN: Thêm hoặc cập nhật thông tin đạo diễn
     * Chỉ người có quyền ADMIN mới có thể truy cập
     */
    @PostMapping("/admin/save")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> save(@Valid @RequestBody DirectorRequest request) {
        directorService.save(request);
        // Trả về Map (JSON) để Frontend dễ xử lý hơn String thuần túy
        return ResponseEntity.ok(Map.of("message", "Lưu thông tin đạo diễn thành công"));
    }

    /**
     * ADMIN: Xóa đạo diễn (Soft delete)
     */
    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        directorService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Xóa đạo diễn thành công"));
    }
}