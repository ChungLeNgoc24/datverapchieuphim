package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.ShowTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowTimeRepository extends JpaRepository<ShowTime, Integer> {

    // 1. Lấy tất cả suất chiếu chưa xóa (Phân trang cho Admin)
    Page<ShowTime> findAllByIsDeleteFalse(Pageable pageable);

    // 2. Lấy danh sách suất chiếu của 1 phim
    List<ShowTime> findAllByMovieIdAndIsDeleteFalse(Integer movieId);

    // 3. Lọc suất chiếu theo phim và ngày cụ thể
    List<ShowTime> findAllByMovieIdAndDateBetweenAndIsDeleteFalse(
            Integer movieId, LocalDateTime start, LocalDateTime end);

    // 4. CHỐT CHẶN QUAN TRỌNG: Kiểm tra trùng giờ chiếu
    // Logic: (Start_Mới < End_Cũ) AND (End_Mới > Start_Cũ)
    @Query("SELECT s FROM ShowTime s WHERE s.movie.id = :movieId " +
            "AND s.date BETWEEN :startOfDay AND :endOfDay " +
            "AND s.isDelete = false " +
            "AND s.startTime < :endTime AND s.endTime > :startTime " +
            "AND (:id IS NULL OR s.id != :id)")
    List<ShowTime> findOverlappingShowtimes(
            @Param("movieId") Integer movieId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("id") Integer id
    );
}