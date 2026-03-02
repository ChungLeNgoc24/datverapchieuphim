package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    /**
     * Lấy danh sách các Role chưa bị xóa mềm.
     */
    List<Role> findByIsDeleteFalse();

    /**
     * PHƯƠNG THỨC QUAN TRỌNG: Tìm kiếm Role theo tên.
     * Dùng để gán quyền mặc định (CUSTOMER/ADMIN) khi tạo tài khoản mới.
     */
    Optional<Role> findByName(String name);
}