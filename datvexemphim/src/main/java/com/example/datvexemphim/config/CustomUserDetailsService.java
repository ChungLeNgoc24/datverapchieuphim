package com.example.datvexemphim.config;

import com.example.datvexemphim.entity.Account;
import com.example.datvexemphim.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service xử lý logic tìm kiếm User trong Database và chuyển đổi sang UserDetails.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AccountRepository accountRepository;

    /**
     * Nạp thông tin người dùng dựa trên Username.
     * Sử dụng @Transactional để duy trì Hibernate Session.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Tìm Account dựa trên username.
        // FIX: Đảm bảo findByUsername sử dụng JOIN FETCH để lấy accountRoles và role bên trong.
        //
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng với username: " + username));

        // 2. Kiểm tra tính khả dụng của tài khoản.
        // Nếu tài khoản bị đánh dấu xóa (isDelete = true) hoặc chưa kích hoạt (isEnable = false).
        if (Boolean.TRUE.equals(account.getIsDelete())) {
            throw new UsernameNotFoundException("Tài khoản " + username + " đã bị xóa.");
        }

        if (Boolean.FALSE.equals(account.getIsEnable())) {
            throw new UsernameNotFoundException("Tài khoản " + username + " chưa được kích hoạt.");
        }

        // 3. Trả về đối tượng CustomUserDetails.
        // CustomUserDetails sẽ chịu trách nhiệm ánh xạ AccountRole sang GrantedAuthority.
        //
        return new CustomUserDetails(account);
    }
}