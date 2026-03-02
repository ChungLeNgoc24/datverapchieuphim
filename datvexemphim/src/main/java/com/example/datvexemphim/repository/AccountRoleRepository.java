package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.AccountRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRoleRepository extends JpaRepository<AccountRole, Integer> {
    // Không cần dùng @Query hay insertManual nữa.
}