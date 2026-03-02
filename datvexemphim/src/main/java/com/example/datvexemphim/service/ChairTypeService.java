package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.ChairTypeDTO;
import com.example.datvexemphim.entity.ChairType;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.ChairTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChairTypeService {
    @Autowired
    private ChairTypeRepository chairTypeRepository;

    // Helper: Chuyển từ Entity sang DTO
    private ChairTypeDTO mapToDTO(ChairType entity) {
        ChairTypeDTO dto = new ChairTypeDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        return dto;
    }

    public List<ChairTypeDTO> findAll() {
        return chairTypeRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ChairTypeDTO findById(Integer id) {
        ChairType entity = chairTypeRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy loại ghế ID: " + id));
        return mapToDTO(entity);
    }

    @Transactional
    public void save(ChairTypeDTO request) {
        ChairType chairType;

        // Nếu có ID thì là cập nhật, không có ID thì là tạo mới
        if (request.getId() != null) {
            chairType = chairTypeRepository.findById(request.getId())
                    .orElseThrow(() -> new AppException("Không tìm thấy loại ghế để cập nhật"));
        } else {
            chairType = new ChairType();
        }

        chairType.setName(request.getName());
        chairTypeRepository.save(chairType);
    }

    @Transactional
    public void delete(Integer id) {
        if (!chairTypeRepository.existsById(id)) {
            throw new AppException("Không tìm thấy loại ghế để xóa");
        }
        chairTypeRepository.deleteById(id);
    }
}