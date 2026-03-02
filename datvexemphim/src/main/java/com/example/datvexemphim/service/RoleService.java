package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.RoleDTO;
import com.example.datvexemphim.entity.Role;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    private RoleDTO mapToDTO(Role role) {
        return RoleDTO.builder()
                .id(role.getId())
                .name(role.getName())
                .build();
    }

    public List<RoleDTO> getAllActive() {
        return roleRepository.findByIsDeleteFalse()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RoleDTO save(RoleDTO roleDTO) {
        Role role = Role.builder()
                .name(roleDTO.getName())
                .isDelete(false)
                .build();
        return mapToDTO(roleRepository.save(role));
    }

    // --- ĐÂY LÀ PHẦN BỔ SUNG HÀM UPDATE ---
    @Transactional
    public RoleDTO update(Integer id, RoleDTO roleDTO) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy vai trò ID: " + id));

        role.setName(roleDTO.getName());
        // Lưu ý: Không cập nhật isDelete ở đây để tránh sai lệch logic xóa mềm

        return mapToDTO(roleRepository.save(role));
    }

    @Transactional
    public void delete(Integer id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy vai trò ID: " + id));
        role.setIsDelete(true);
        roleRepository.save(role);
    }
}