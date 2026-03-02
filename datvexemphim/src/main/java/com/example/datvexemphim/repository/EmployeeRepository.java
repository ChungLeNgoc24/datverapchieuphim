package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, String> {

    // 1. Lấy danh sách nhân viên chưa bị xóa
    List<Employee> findAllByIsDeleteFalse();

    // 2. Tìm kiếm theo tên (Dùng Query Method thay vì @Query viết tay)
    List<Employee> findByFullNameContainingAndIsDeleteFalse(String name);

    // 3. Tìm theo ID và chưa xóa (Đã khớp String id)
    Optional<Employee> findByIdAndIsDeleteFalse(String id);

    // 4. Tìm theo Username của tài khoản (Rất quan trọng để lấy Profile)
    Optional<Employee> findByAccount_Username(String username);

    // 5. Kiểm tra email đã tồn tại chưa (Dùng cho tạo mới)
    boolean existsByEmail(String email);

    // 6. Kiểm tra email tồn tại ở người khác (Dùng cho cập nhật)
    boolean existsByEmailAndIdNot(String email, String id);

    // 7. Kiểm tra số điện thoại
    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, String id);
}