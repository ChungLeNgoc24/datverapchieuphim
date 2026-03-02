package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.MovieTypeRequest;
import com.example.datvexemphim.entity.MovieType;
import com.example.datvexemphim.exception.AppException; // Giả sử bạn có class xử lý lỗi
import com.example.datvexemphim.repository.MovieTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovieTypeService {

    @Autowired
    private MovieTypeRepository movieTypeRepository;

    // Lấy danh sách thể loại cho phía người dùng (chỉ lấy loại chưa xóa)
    public List<MovieType> findAll() {
        return movieTypeRepository.findAllByIsDeleteFalse();
    }

    @Transactional
    public void save(MovieTypeRequest request) {
        MovieType movieType;

        if (request.getId() != null) {
            // CẬP NHẬT: Phải tìm xem có tồn tại không, không có thì báo lỗi
            movieType = movieTypeRepository.findById(request.getId())
                    .orElseThrow(() -> new AppException("Không tìm thấy thể loại phim với ID: " + request.getId()));
        } else {
            // THÊM MỚI: Kiểm tra trùng tên trước khi lưu
            if (movieTypeRepository.existsByNameIgnoreCaseAndIsDeleteFalse(request.getName())) {
                throw new AppException("Tên thể loại phim '" + request.getName() + "' đã tồn tại!");
            }
            movieType = new MovieType();
            movieType.setIsDelete(false); // Mặc định là chưa xóa khi tạo mới
        }

        movieType.setName(request.getName());
        movieTypeRepository.save(movieType);
    }

    @Transactional
    public void delete(Integer id) {
        // Tìm trực tiếp, nếu không có thì báo lỗi luôn thay vì để null
        MovieType movieType = movieTypeRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy thể loại phim để xóa!"));

        movieType.setIsDelete(true); // Xóa mềm
        movieTypeRepository.save(movieType);
    }
}