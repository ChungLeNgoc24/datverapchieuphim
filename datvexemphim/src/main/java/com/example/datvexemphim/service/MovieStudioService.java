package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.MovieStudioRequest;
import com.example.datvexemphim.entity.MovieStudio;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.MovieStudioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovieStudioService {

    @Autowired
    private MovieStudioRepository movieStudioRepository;

    public List<MovieStudio> findAll() {
        return movieStudioRepository.findAllByIsDeleteFalse();
    }

    @Transactional
    public void save(MovieStudioRequest request) {
        MovieStudio studio;
        if (request.getId() != null) {
            studio = movieStudioRepository.findById(request.getId())
                    .orElseThrow(() -> new AppException("Không tìm thấy hãng phim ID: " + request.getId()));
        } else {
            if (movieStudioRepository.existsByNameIgnoreCaseAndIsDeleteFalse(request.getName())) {
                throw new AppException("Tên hãng phim này đã tồn tại!");
            }
            studio = new MovieStudio();
        }
        studio.setName(request.getName());
        studio.setIsDelete(request.getIsDelete() != null ? request.getIsDelete() : false);
        movieStudioRepository.save(studio);
    }

    @Transactional
    public void delete(Integer id) {
        MovieStudio studio = movieStudioRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy hãng phim để xóa!"));
        studio.setIsDelete(true);
        movieStudioRepository.save(studio);
    }
}