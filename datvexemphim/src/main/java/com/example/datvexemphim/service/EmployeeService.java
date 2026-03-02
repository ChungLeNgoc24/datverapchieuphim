package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.EmployeeDTO;
import com.example.datvexemphim.dto.EmployeeRequest;
import com.example.datvexemphim.entity.Account;
import com.example.datvexemphim.entity.Employee;
import com.example.datvexemphim.entity.Position;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.AccountRepository;
import com.example.datvexemphim.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EmployeeService {
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private AccountRepository accountRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    // Map từ Entity sang DTO để trả về cho React
    private EmployeeDTO mapToDTO(Employee employee) {
        return EmployeeDTO.builder()
                .id(employee.getId())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .phoneNumber(employee.getPhoneNumber())
                .address(employee.getAddress())
                .cardId(employee.getCardId())
                .birthday(employee.getBirthday())
                .image(employee.getImage())
                .gender(employee.getGender())
                .username(employee.getAccount() != null ? employee.getAccount().getUsername() : null)
                .isActivated(employee.getIsActivated())
                .positionId(employee.getPosition() != null ? employee.getPosition().getId() : null)
                .positionName(employee.getPosition() != null ? employee.getPosition().getName() : null)
                .build();
    }

    // --- READ ---
    public List<EmployeeDTO> getAllActive() {
        return employeeRepository.findAllByIsDeleteFalse().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public EmployeeDTO getByIdDTO(String id) {
        Employee employee = employeeRepository.findByIdAndIsDeleteFalse(id)
                .orElseThrow(() -> new AppException("Không tìm thấy nhân viên ID: " + id));
        return mapToDTO(employee);
    }

    // --- CREATE ---
    @Transactional
    public EmployeeDTO saveNewEmployee(EmployeeRequest dto) {
        if (accountRepository.existsById(dto.getUsername())) {
            throw new AppException("Tên đăng nhập '" + dto.getUsername() + "' đã tồn tại!");
        }
        if (employeeRepository.existsByPhoneNumber(dto.getPhoneNumber())) {
            throw new AppException("Số điện thoại này đã được sử dụng!");
        }

        // 1. Tạo Account
        Account account = new Account();
        account.setUsername(dto.getUsername());
        // Mặc định là 123456 nếu React không gửi pass
        String pass = (dto.getPassword() != null && !dto.getPassword().isEmpty()) ? dto.getPassword() : "123456";
        account.setPassword(passwordEncoder.encode(pass));
        account.setIsEnable(true);
        account.setIsDelete(false);
        account = accountRepository.save(account);

        // 2. Tạo Employee
        Employee employee = new Employee();
        // Dùng ID từ React gửi lên (NV001, NV002...) thay vì random nếu bạn muốn quản lý theo mã
        employee.setId(dto.getId() != null && !dto.getId().isEmpty() ? dto.getId() : "NV-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());

        mapDtoToEntity(dto, employee);
        employee.setIsDelete(false);
        employee.setIsActivated(true);
        employee.setAccount(account);

        return mapToDTO(employeeRepository.save(employee));
    }

    // --- UPDATE ---
    @Transactional
    public EmployeeDTO updateEmployee(String id, EmployeeRequest dto) {
        Employee employee = employeeRepository.findByIdAndIsDeleteFalse(id)
                .orElseThrow(() -> new AppException("Nhân viên không tồn tại hoặc đã bị xóa"));

        // Validate tránh trùng dữ liệu với người khác
        if (employeeRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new AppException("Email đã được sử dụng bởi nhân viên khác!");
        }
        if (employeeRepository.existsByPhoneNumberAndIdNot(dto.getPhoneNumber(), id)) {
            throw new AppException("Số điện thoại đã được sử dụng bởi nhân viên khác!");
        }

        // 1. Cập nhật thông tin Account (Mật khẩu & Trạng thái)
        if (employee.getAccount() != null) {
            Account account = employee.getAccount();

            // Logic xử lý mật khẩu từ React gửi lên
            if (dto.getPassword() != null &&
                    !dto.getPassword().isEmpty() &&
                    !dto.getPassword().equals("KEEP_OLD_PASSWORD")) {
                account.setPassword(passwordEncoder.encode(dto.getPassword()));
            }

            account.setIsEnable(dto.getIsActivated());
            accountRepository.save(account);
        }

        // 2. Cập nhật thông tin cá nhân
        mapDtoToEntity(dto, employee);
        employee.setIsActivated(dto.getIsActivated());

        return mapToDTO(employeeRepository.save(employee));
    }

    // --- DELETE ---
    @Transactional
    public void softDelete(String id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy nhân viên ID: " + id));

        employee.setIsDelete(true);
        employee.setIsActivated(false);

        if (employee.getAccount() != null) {
            Account account = employee.getAccount();
            account.setIsEnable(false);
            account.setIsDelete(true);
            accountRepository.save(account);
        }
        employeeRepository.save(employee);
    }

    private void mapDtoToEntity(EmployeeRequest dto, Employee employee) {
        employee.setFullName(dto.getFullName());
        employee.setBirthday(dto.getBirthday());
        employee.setAddress(dto.getAddress());
        employee.setCardId(dto.getCardId());
        employee.setEmail(dto.getEmail());
        employee.setPhoneNumber(dto.getPhoneNumber());
        employee.setGender(dto.getGender());
        employee.setImage(dto.getImage());

        if (dto.getPositionId() != null) {
            Position pos = new Position();
            pos.setId(dto.getPositionId());
            employee.setPosition(pos);
        }
    }
}