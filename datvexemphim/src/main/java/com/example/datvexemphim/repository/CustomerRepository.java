package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {

    // Tìm tất cả khách hàng chưa bị xóa
    List<Customer> findAllByIsDeleteFalse();

    // Dùng Optional để tránh Null khi không tìm thấy username
    Optional<Customer> findByAccount_Username(String username);

    // Tìm theo email (dùng cho chức năng quên mật khẩu/kiểm tra trùng lặp)
    Optional<Customer> findByEmail(String email);

    // Kiểm tra nhanh sự tồn tại của email
    boolean existsByEmail(String email);
}