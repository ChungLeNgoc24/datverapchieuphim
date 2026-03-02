package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.AccountDTO;
import com.example.datvexemphim.entity.*;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AccountService {

    @Autowired private AccountRepository accountRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private AccountRoleRepository accountRoleRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JavaMailSender mailSender;

    private AccountDTO mapToDTO(Account account) {
        return AccountDTO.builder()
                .username(account.getUsername())
                .isEnable(account.getIsEnable())
                .roleNames(account.getAccountRoles() != null ?
                        account.getAccountRoles().stream()
                                .map(ar -> ar.getRole().getName())
                                .collect(Collectors.toSet()) : new HashSet<>())
                .build();
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getAll() {
        return accountRepository.findByIsDeleteFalse().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountDTO getById(String username) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new AppException("Không tìm thấy tài khoản: " + username));
        return mapToDTO(account);
    }

    /**
     * FIX DỨT ĐIỂM:
     * 1. Sử dụng Integer (3) khớp với INT trong SQL script.
     * 2. Sử dụng saveAndFlush để ép Hibernate bắn SQL cho cả 3 bảng ngay lập tức.
     */
    @Transactional
    public AccountDTO create(Account account) {
        // 1. Kiểm tra trùng
        if (accountRepository.existsByUsername(account.getUsername())) {
            throw new AppException("Tên đăng nhập đã tồn tại!");
        }

        // 2. Setup Account cơ bản
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        account.setIsDelete(false);
        account.setIsEnable(true);

        // 3. Chuẩn bị Role - Sử dụng Integer 3 (khớp với INT trong SQL)
        Role customerRole = roleRepository.findById(3)
                .orElseThrow(() -> new AppException("Lỗi: Role ID 3 không tồn tại!"));
        System.out.println(customerRole);

        // 4. Tạo AccountRole và ép link 2 chiều (Dùng hàm Helper)
        AccountRole ar = AccountRole.builder()
                .account(account)
                .role(customerRole)
                .isDelete(false)
                .build();
        System.out.println(ar);
        account.addAccountRole(ar); // Đồng bộ 2 chiều để Hibernate thấy khóa ngoại

        // 5. Tạo Customer và gắn vào Account (Dùng hàm Helper)
        Customer newCustomer = Customer.builder()
                .id(UUID.randomUUID().toString().substring(0, 8))
                .fullName("Khách hàng mới")
                .account(account)
                .isDelete(false)
                .email(account.getUsername() + "@cinema.com")
                .build();
        account.setCustomer(newCustomer); // Thiết lập quan hệ 1-1

        // 6. LƯU VÀ ÉP ĐỒNG BỘ NGAY LẬP TỨC
        // CascadeType.ALL sẽ tự động chèn dữ liệu vào bảng account_role và customer
        Account savedAccount = accountRepository.saveAndFlush(account);

        return mapToDTO(savedAccount);
    }

    @Transactional
    public AccountDTO update(String username, Account accountDetails) {
        Account account = accountRepository.findById(username)
                .orElseThrow(() -> new AppException("Tài khoản không tồn tại"));

        if (accountDetails.getPassword() != null && !accountDetails.getPassword().isEmpty()) {
            account.setPassword(passwordEncoder.encode(accountDetails.getPassword()));
        }
        if (accountDetails.getIsEnable() != null) {
            account.setIsEnable(accountDetails.getIsEnable());
        }

        return mapToDTO(accountRepository.save(account));
    }

    @Transactional
    public void delete(String username) {
        Account account = accountRepository.findById(username)
                .orElseThrow(() -> new AppException("Không tìm thấy tài khoản để xóa"));
        account.setIsDelete(true);
        accountRepository.save(account);
    }

    @Transactional
    public void sendOtp(String email) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("Email không tồn tại trong hệ thống!"));

        Account account = customer.getAccount();
        if (account == null) throw new AppException("Khách hàng chưa có tài khoản!");

        String otp = String.valueOf((int) ((Math.random() * 900000) + 100000));
        account.setVerificationCode(otp);
        accountRepository.save(account);

        sendEmail(email, "Mã OTP đặt lại mật khẩu", "Mã của bạn là: " + otp);
    }

    @Transactional
    public void resetPassword(String email, String otp, String newPassword) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("Email không hợp lệ!"));

        Account account = customer.getAccount();
        if (account.getVerificationCode() == null || !account.getVerificationCode().equals(otp)) {
            throw new AppException("Mã xác nhận không chính xác!");
        }

        account.setPassword(passwordEncoder.encode(newPassword));
        account.setVerificationCode(null);
        accountRepository.save(account);
    }

    private void sendEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        mailSender.send(message);
    }
}