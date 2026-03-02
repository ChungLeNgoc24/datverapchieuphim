package com.example.datvexemphim.config;

import com.example.datvexemphim.entity.Account;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * Class bọc thông tin người dùng từ Entity Account để Spring Security có thể hiểu.
 */
public class CustomUserDetails implements UserDetails {

    private final Account account;

    public CustomUserDetails(Account account) {
        this.account = account;
    }

    /**
     * FIX: Truy xuất Roles thông qua bảng trung gian AccountRole.
     * Đảm bảo ánh xạ đúng từ Account -> AccountRole -> Role -> Name.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Kiểm tra an toàn: Sử dụng getAccountRoles() thay vì getRoles()
        if (account.getAccountRoles() == null || account.getAccountRoles().isEmpty()) {
            return Collections.emptyList();
        }

        // Ánh xạ từng AccountRole sang SimpleGrantedAuthority
        return account.getAccountRoles().stream()
                .map(accountRole -> {
                    // Lấy đối tượng Role từ thực thể trung gian AccountRole
                    String roleName = accountRole.getRole().getName().toUpperCase().trim();

                    // Chuẩn hóa tiền tố "ROLE_" để khớp với Spring Security hasRole()
                    if (!roleName.startsWith("ROLE_")) {
                        roleName = "ROLE_" + roleName;
                    }
                    return new SimpleGrantedAuthority(roleName);
                })
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return account.getPassword();
    }

    @Override
    public String getUsername() {
        return account.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Trạng thái hoạt động dựa trên trường isDelete và isEnable trong DB.
     */
    @Override
    public boolean isEnabled() {
        // Tài khoản hoạt động khi chưa xóa và được kích hoạt
        boolean isNotDeleted = (account.getIsDelete() != null && !account.getIsDelete());
        boolean isEnabled = (account.getIsEnable() != null && account.getIsEnable());
        return isNotDeleted && isEnabled;
    }

    public Account getAccount() {
        return this.account;
    }
}