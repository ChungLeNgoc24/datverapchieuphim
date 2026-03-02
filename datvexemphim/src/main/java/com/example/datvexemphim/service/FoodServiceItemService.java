package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.FoodServiceDTO;
import com.example.datvexemphim.entity.FoodService;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.FoodServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoodServiceItemService {

    @Autowired
    private FoodServiceRepository foodServiceRepository;

    public List<FoodService> getAllActive() {
        return foodServiceRepository.findAllByIsDeleteFalse();
    }

    public FoodService getById(Integer id) {
        return foodServiceRepository.findById(id)
                .filter(s -> !s.getIsDelete())
                .orElseThrow(() -> new AppException("Dịch vụ ăn uống không tồn tại!"));
    }

    @Transactional
    public FoodService create(FoodServiceDTO dto) {
        FoodService food = FoodService.builder()
                .name(dto.getName())
                .price(dto.getPrice())
                .image(dto.getImage())
                .description(dto.getDescription())
                .isDelete(false)
                .build();
        return foodServiceRepository.save(food);
    }

    @Transactional
    public FoodService update(Integer id, FoodServiceDTO dto) {
        FoodService food = getById(id);
        food.setName(dto.getName());
        food.setPrice(dto.getPrice());
        food.setImage(dto.getImage());
        food.setDescription(dto.getDescription());
        return foodServiceRepository.save(food);
    }

    @Transactional
    public void delete(Integer id) {
        FoodService food = getById(id);
        food.setIsDelete(true);
        foodServiceRepository.save(food);
    }
}