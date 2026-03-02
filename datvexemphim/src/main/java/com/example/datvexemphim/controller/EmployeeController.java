package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.EmployeeDTO;
import com.example.datvexemphim.dto.EmployeeRequest;
import com.example.datvexemphim.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/employees")
@CrossOrigin("*")
// Thêm phân quyền Admin cho toàn bộ Controller này
@PreAuthorize("hasRole('ADMIN')")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // 1. LẤY DANH SÁCH NHÂN VIÊN (Trả về List DTO)
    @GetMapping
    public ResponseEntity<List<EmployeeDTO>> getAll() {
        return ResponseEntity.ok(employeeService.getAllActive());
    }

    // 2. LẤY CHI TIẾT 1 NHÂN VIÊN
    // Lưu ý: Trong Service bạn đặt tên là getByIdDTO, hãy gọi đúng tên đó
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO> getById(@PathVariable String id) {
        return ResponseEntity.ok(employeeService.getByIdDTO(id));
    }

    // 3. THÊM MỚI NHÂN VIÊN (Giữ lại thông báo String)
    @PostMapping("/create")
    public ResponseEntity<String> create(@Valid @RequestBody EmployeeRequest dto) {
        employeeService.saveNewEmployee(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Thêm nhân viên thành công!");
    }

    // 4. CẬP NHẬT THÔNG TIN NHÂN VIÊN (Giữ lại thông báo String)
    @PutMapping("/update/{id}")
    public ResponseEntity<String> update(@PathVariable String id, @Valid @RequestBody EmployeeRequest dto) {
        employeeService.updateEmployee(id, dto);
        return ResponseEntity.ok("Cập nhật nhân viên thành công!");
    }

    // 5. XÓA NHÂN VIÊN (Giữ lại thông báo String)
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable String id) {
        employeeService.softDelete(id);
        return ResponseEntity.ok("Xóa nhân viên thành công (Vô hiệu hóa)!");
    }
}