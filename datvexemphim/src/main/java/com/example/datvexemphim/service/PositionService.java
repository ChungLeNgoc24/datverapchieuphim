package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.PositionDTO;
import com.example.datvexemphim.entity.Position;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.PositionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PositionService {

    @Autowired
    private PositionRepository positionRepository;

    /**
     * Chuyển đổi từ Entity sang DTO
     */
    private PositionDTO mapToDTO(Position position) {
        PositionDTO dto = new PositionDTO();
        dto.setId(position.getId());
        dto.setName(position.getName());
        return dto;
    }

    /**
     * Chuyển đổi từ DTO sang Entity (Dùng cho Create/Update)
     */
    private Position mapToEntity(PositionDTO dto) {
        Position position = new Position();
        position.setId(dto.getId());
        position.setName(dto.getName());
        return position;
    }

    public List<PositionDTO> getAllActive() {
        return positionRepository.findByIsDeleteFalse()
                .stream()
                .map(this::mapToDTO) // Chuyển từng Entity trong list thành DTO
                .collect(Collectors.toList());
    }

    @Transactional
    public PositionDTO save(PositionDTO positionDTO) {
        Position position = mapToEntity(positionDTO);
        position.setIsDelete(false); // Đảm bảo luôn là false khi tạo mới

        Position savedPosition = positionRepository.save(position);
        return mapToDTO(savedPosition);
    }

    @Transactional
    public PositionDTO update(Integer id, PositionDTO detailsDTO) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy chức vụ với ID: " + id));

        position.setName(detailsDTO.getName());
        // Không cần map lại id hay isDelete để đảm bảo tính toàn vẹn dữ liệu

        Position updatedPosition = positionRepository.save(position);
        return mapToDTO(updatedPosition);
    }

    @Transactional
    public void delete(Integer id) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy chức vụ để xóa"));

        position.setIsDelete(true); // Soft delete
        positionRepository.save(position);
    }
}