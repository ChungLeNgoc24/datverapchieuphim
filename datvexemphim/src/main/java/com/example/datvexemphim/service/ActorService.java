package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.ActorRequest;
import com.example.datvexemphim.entity.Actor;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.ActorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActorService {

    @Autowired
    private ActorRepository actorRepository;

    public List<Actor> findAll() {
        return actorRepository.findAllByIsDeleteFalse();
    }

    @Transactional
    public void save(ActorRequest request) {
        Actor actor;
        if (request.getId() != null) {
            actor = actorRepository.findById(request.getId())
                    .orElseThrow(() -> new AppException("Không tìm thấy diễn viên ID: " + request.getId()));
        } else {
            if (actorRepository.existsByNameIgnoreCaseAndIsDeleteFalse(request.getName())) {
                throw new AppException("Diễn viên này đã tồn tại!");
            }
            actor = new Actor();
        }
        actor.setName(request.getName());
        actor.setIsDelete(request.getIsDelete() != null ? request.getIsDelete() : false);
        actorRepository.save(actor);
    }

    @Transactional
    public void delete(Integer id) {
        Actor actor = actorRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy diễn viên để xóa!"));
        actor.setIsDelete(true);
        actorRepository.save(actor);
    }
}