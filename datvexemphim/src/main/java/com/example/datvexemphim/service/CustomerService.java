package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.CustomerDTO;
import com.example.datvexemphim.dto.CustomerRequest;
import com.example.datvexemphim.entity.*;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    @Autowired private AccountRepository accountRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // Helper: Chuyển đổi từ Entity sang DTO để trả về Frontend
    private CustomerDTO mapToDTO(Customer customer) {
        if (customer == null) return null;

        return CustomerDTO.builder()
                .id(customer.getId())
                .fullName(customer.getFullName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .address(customer.getAddress())
                .birthday(customer.getBirthday())
                .cardId(customer.getCardId())
                .gender(customer.getGender())
                .username(customer.getAccount() != null ? customer.getAccount().getUsername() : null)
                .build();
    }

    @Transactional(readOnly = true)
    public List<CustomerDTO> getAllActive() {
        return customerRepository.findAllByIsDeleteFalse().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CustomerDTO getById(String id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy khách hàng với ID: " + id));
        return mapToDTO(customer);
    }

    /**
     * FIX DỨT ĐIỂM:
     * 1. Gán quyền mặc định ROLE_CUSTOMER (ID 3 kiểu Integer).
     * 2. Dùng saveAndFlush để ép bắn đủ 3 lệnh SQL Insert.
     */
    @Transactional
    public CustomerDTO registerCustomer(CustomerRequest dto) {
        // 1. Kiểm tra tồn tại username
        if (accountRepository.existsById(dto.getUsername())) {
            throw new AppException("Tên đăng nhập đã tồn tại!");
        }

        // 2. Kiểm tra tồn tại email
        if (customerRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new AppException("Email này đã được sử dụng!");
        }

        // 3. Lấy Role mặc định (Sử dụng Integer 3 khớp với INT trong SQL)
        Role customerRole = roleRepository.findById(3)
                .orElseThrow(() -> new AppException("Lỗi hệ thống: Role CUSTOMER (ID 3) không tồn tại!"));

        // 4. Tạo Account (Dùng Builder, @Builder.Default trong Entity sẽ lo phần khởi tạo Set)
        Account account = Account.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .isEnable(true)
                .isDelete(false)
                .build();

        // 5. Tạo AccountRole và ép quan hệ 2 chiều qua Helper Method
        // Giúp Hibernate điền giá trị username vào bảng account_role
        AccountRole ar = AccountRole.builder()
                .role(customerRole)
                .isDelete(false)
                .build();
        account.addAccountRole(ar); // Quan trọng nhất để Insert bảng account_role

        // 6. Tạo Customer và gắn vào Account qua Helper Method
        Customer customer = Customer.builder()
                .id(UUID.randomUUID().toString().substring(0, 10))
                .fullName(dto.getFullName())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .address(dto.getAddress())
                .birthday(dto.getBirthday())
                .cardId(dto.getCardId())
                .gender(dto.getGender())
                .isDelete(false)
                .build();
        account.setCustomer(customer); // Thiết lập quan hệ 1-1 để Insert bảng customer

        // 7. CHỐT HẠ: saveAndFlush trên Account
        // Hibernate sẽ bắn 3 lệnh INSERT: account -> account_role -> customer
        Account savedAccount = accountRepository.saveAndFlush(account);

        return mapToDTO(savedAccount.getCustomer());
    }

    @Transactional
    public CustomerDTO updateCustomer(String id, CustomerRequest dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new AppException("Khách hàng không tồn tại"));

        customer.setFullName(dto.getFullName());
        customer.setEmail(dto.getEmail());
        customer.setPhoneNumber(dto.getPhoneNumber());
        customer.setAddress(dto.getAddress());
        customer.setBirthday(dto.getBirthday());
        customer.setCardId(dto.getCardId());
        customer.setGender(dto.getGender());

        return mapToDTO(customerRepository.save(customer));
    }

    @Transactional
    public void deleteCustomer(String id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy khách hàng để xóa"));

        customer.setIsDelete(true);
        if (customer.getAccount() != null) {
            customer.getAccount().setIsDelete(true);
        }
        customerRepository.save(customer);
    }
}