package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.RatingMovie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingMovieRepository extends JpaRepository<RatingMovie, Integer> {

    // Lấy danh sách đánh giá của 1 phim
    List<RatingMovie> findByMovieIdAndIsDeleteFalse(Integer movieId);

    // Tính điểm trung bình của một bộ phim
    @Query("SELECT AVG(r.rating) FROM RatingMovie r WHERE r.movie.id = :movieId AND r.isDelete = false")
    Double getAverageRatingByMovieId(@Param("movieId") Integer movieId);
}