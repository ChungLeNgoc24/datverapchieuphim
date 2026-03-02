package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Integer> {

    // 1. Lấy tất cả phim chưa bị xóa (Sử dụng List như cũ của bạn)
    List<Movie> findAllByIsDeleteFalse();

    // 2. Lấy phim chưa xóa có phân trang (Cực kỳ quan trọng cho trang chủ)
    Page<Movie> findByIsDeleteFalse(Pageable pageable);

    // 3. Tìm kiếm phim theo tên (Không phân biệt hoa thường)
    Page<Movie> findByNameContainingIgnoreCaseAndIsDeleteFalse(String name, Pageable pageable);

    // 4. Lọc phim theo Thể loại (Dùng Query để chọc vào bảng Many-to-Many)
    @Query("SELECT m FROM Movie m JOIN m.movieTypes mt WHERE mt.id = :typeId AND m.isDelete = false")
    Page<Movie> findByMovieTypeId(@Param("typeId") Integer typeId, Pageable pageable);

    // 5. Tìm phim đang chiếu (status có thể là 'Đang chiếu')
    List<Movie> findByStatusAndIsDeleteFalse(String status);

}