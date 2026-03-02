package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.RatingMovieDTO;
import com.example.datvexemphim.entity.Movie;
import com.example.datvexemphim.entity.RatingMovie;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.MovieRepository;
import com.example.datvexemphim.repository.RatingMovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RatingMovieService {

    @Autowired private RatingMovieRepository ratingRepository;
    @Autowired private MovieRepository movieRepository;

    public List<RatingMovie> getRatingsByMovie(Integer movieId) {
        return ratingRepository.findByMovieIdAndIsDeleteFalse(movieId);
    }

    public Double getAverageRating(Integer movieId) {
        Double avg = ratingRepository.getAverageRatingByMovieId(movieId);
        return (avg != null) ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    @Transactional
    public RatingMovie addRating(RatingMovieDTO dto, String username) {
        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() -> new AppException("Phim không tồn tại!"));

        RatingMovie rating = RatingMovie.builder()
                .movie(movie)
                .rating(dto.getRating())
                .username(username)
                .isDelete(false)
                .build();

        return ratingRepository.save(rating);
    }

    @Transactional
    public void softDelete(Integer id) {
        RatingMovie r = ratingRepository.findById(id)
                .orElseThrow(() -> new AppException("Đánh giá không tồn tại!"));
        r.setIsDelete(true);
        ratingRepository.save(r);
    }
}