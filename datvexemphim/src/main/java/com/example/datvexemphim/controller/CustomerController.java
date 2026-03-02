package com.example.datvexemphim.controller;

import com.example.datvexemphim.dto.CustomerDTO;
import com.example.datvexemphim.dto.CustomerRequest;
import com.example.datvexemphim.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin("*")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    // 1. Lấy danh sách (Chỉ Admin/Nhân viên)
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public List<CustomerDTO> getAll() {
        return customerService.getAllActive();
    }

    // 2. Xem chi tiết theo ID (Admin hoặc chính chủ)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @securityService.isOwner(#id)")
    public ResponseEntity<CustomerDTO> getById(@PathVariable String id) {
        return ResponseEntity.ok(customerService.getById(id));
    }

    // 3. Đăng ký khách hàng mới (Công khai - Public)
    @PostMapping("/public/register")
    public ResponseEntity<CustomerDTO> register(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.registerCustomer(request));
    }

    // 4. Cập nhật thông tin (Admin hoặc chính chủ)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @securityService.isOwner(#id)")
    public ResponseEntity<CustomerDTO> update(@PathVariable String id, @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    // 5. Xóa khách hàng (Chỉ Admin)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}