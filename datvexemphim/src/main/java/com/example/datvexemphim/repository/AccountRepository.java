package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    // Lấy tất cả tài khoản chưa bị xóa
    List<Account> findByIsDeleteFalse();

    // Kiểm tra xem username đã tồn tại trong hệ thống chưa
    boolean existsByUsername(String username);

    /**
     * FIX: Thay đổi đường dẫn JOIN từ 'a.roles' thành 'a.accountRoles'
     * Chúng ta cần FETCH đồng thời bảng trung gian AccountRole và bảng Role để có đủ dữ liệu quyền.
     *
     */
    @Query("SELECT a FROM Account a " +
            "LEFT JOIN FETCH a.accountRoles ar " +
            "LEFT JOIN FETCH ar.role " +
            "WHERE a.username = :username AND (a.isDelete IS NULL OR a.isDelete = false)")
    Optional<Account> findByUsername(@Param("username") String username);

    /**
     * Alias cho findByUsername để giữ tính tương thích với Service
     */
    default Optional<Account> findByUsernameWithRoles(String username) {
        return findByUsername(username);
    }
}