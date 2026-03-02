package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.ShowTimeRequest;
import com.example.datvexemphim.entity.Movie;
import com.example.datvexemphim.entity.Room; // Thêm import
import com.example.datvexemphim.entity.ShowTime;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.MovieRepository;
import com.example.datvexemphim.repository.RoomRepository; // Thêm import
import com.example.datvexemphim.repository.ShowTimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ShowTimeService {

    @Autowired private ShowTimeRepository showTimeRepository;
    @Autowired private MovieRepository movieRepository;
    @Autowired private RoomRepository roomRepository; // Bước 1: Inject RoomRepository

    public ShowTime getById(Integer id) {
        return showTimeRepository.findById(id)
                .filter(s -> !s.getIsDelete())
                .orElseThrow(() -> new AppException("Lịch chiếu không tồn tại hoặc đã bị xóa"));
    }

    public List<ShowTime> getByMovieAndDate(Integer movieId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return showTimeRepository.findAllByMovieIdAndDateBetweenAndIsDeleteFalse(movieId, startOfDay, endOfDay);
    }

    public Page<ShowTime> getAll(Pageable pageable) {
        return showTimeRepository.findAllByIsDeleteFalse(pageable);
    }

    @Transactional
    public void save(ShowTimeRequest request) {
        // --- BƯỚC 1: KIỂM TRA TRÙNG LỊCH (OVERLAP CHECK) ---
        LocalDateTime startOfDay = request.getDate().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = request.getDate().toLocalDate().atTime(LocalTime.MAX);

        List<ShowTime> overlaps = showTimeRepository.findOverlappingShowtimes(
                request.getMovieId(),
                startOfDay,
                endOfDay,
                request.getStartTime(),
                request.getEndTime(),
                request.getId()
        );

        if (!overlaps.isEmpty()) {
            throw new AppException("Lỗi: Thời gian chiếu (" + request.getStartTime() + " - " + request.getEndTime() +
                    ") trùng với một lịch chiếu khác đã tồn tại!");
        }

        // --- BƯỚC 2: XỬ LÝ LƯU DỮ LIỆU ---
        ShowTime showTime;
        if (request.getId() != null) {
            showTime = getById(request.getId());
        } else {
            showTime = new ShowTime();
            showTime.setIsDelete(false);
        }

        // Lấy thông tin Phim
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new AppException("Phim không tồn tại"));

        // Bước 2: Lấy thông tin Phòng chiếu từ Request (Sửa lỗi "Chưa xếp")
        if (request.getRoomId() == null) {
            throw new AppException("Vui lòng chọn phòng chiếu cho suất chiếu này!");
        }
        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new AppException("Phòng chiếu không tồn tại"));

        showTime.setDate(request.getDate());
        showTime.setStartTime(request.getStartTime());
        showTime.setEndTime(request.getEndTime());
        showTime.setMovie(movie);
        showTime.setRoom(room); // Quan trọng: Gán đối tượng Room vào ShowTime
        showTime.setSoldOut(request.getSoldOut() != null && request.getSoldOut());

        showTimeRepository.save(showTime);
    }

    @Transactional
    public void delete(Integer id) {
        ShowTime showTime = getById(id);
        showTime.setIsDelete(true);
        showTimeRepository.save(showTime);
    }

    public List<ShowTime> getByMovie(Integer movieId) {
        return showTimeRepository.findAllByMovieIdAndIsDeleteFalse(movieId);
    }
}