package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.PromotionDTO;
import com.example.datvexemphim.entity.Promotion;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.PromotionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PromotionService {

    @Autowired
    private PromotionRepository promotionRepository;

    public List<Promotion> getAllActive() {
        return promotionRepository.findAllByIsDeleteFalse();
    }

    public Promotion getById(Integer id) {
        return promotionRepository.findById(id)
                .filter(p -> !p.getIsDelete())
                .orElseThrow(() -> new AppException("Khuyến mãi không tồn tại hoặc đã hết hạn!"));
    }

    @Transactional
    public Promotion create(PromotionDTO dto) {
        Promotion promotion = Promotion.builder()
                .name(dto.getName())
                .title(dto.getTitle())
                .content(dto.getContent())
                .description(dto.getDescription())
                .conditionPromotion(dto.getConditionPromotion())
                .image(dto.getImage())
                .location(dto.getLocation())
                .time(dto.getTime())
                .isDelete(false)
                .build();
        return promotionRepository.save(promotion);
    }

    @Transactional
    public Promotion update(Integer id, PromotionDTO dto) {
        Promotion p = getById(id);
        p.setName(dto.getName());
        p.setTitle(dto.getTitle());
        p.setContent(dto.getContent());
        p.setDescription(dto.getDescription());
        p.setConditionPromotion(dto.getConditionPromotion());
        p.setImage(dto.getImage());
        p.setLocation(dto.getLocation());
        p.setTime(dto.getTime());
        return promotionRepository.save(p);
    }

    @Transactional
    public void softDelete(Integer id) {
        Promotion p = getById(id);
        p.setIsDelete(true);
        promotionRepository.save(p);
    }
}