package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.DirectorRequest;
import com.example.datvexemphim.entity.Director;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.DirectorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DirectorService {

    @Autowired
    private DirectorRepository directorRepository;

    /**
     * Lấy danh sách đạo diễn cho khách hàng (chỉ lấy người chưa xóa)
     */
    public List<Director> findAll() {
        return directorRepository.findAllByIsDeleteFalse();
    }

    /**
     * Lưu hoặc cập nhật thông tin đạo diễn
     */
    @Transactional
    public void save(DirectorRequest request) {
        Director director;

        if (request.getId() != null) {
            // CẬP NHẬT: Tìm đạo diễn cũ, nếu không thấy thì báo lỗi
            director = directorRepository.findById(request.getId())
                    .orElseThrow(() -> new AppException("Không tìm thấy đạo diễn với ID: " + request.getId()));
        } else {
            // THÊM MỚI: Kiểm tra trùng tên để tránh rác dữ liệu
            if (directorRepository.existsByNameIgnoreCaseAndIsDeleteFalse(request.getName())) {
                throw new AppException("Tên đạo diễn '" + request.getName() + "' đã tồn tại!");
            }
            director = new Director();
            director.setIsDelete(false); // Đảm bảo trạng thái mặc định
        }

        director.setName(request.getName());
        directorRepository.save(director);
    }

    /**
     * Xóa mềm đạo diễn
     */
    @Transactional
    public void delete(Integer id) {
        Director director = directorRepository.findById(id)
                .orElseThrow(() -> new AppException("Không tìm thấy đạo diễn để xóa!"));

        director.setIsDelete(true);
        directorRepository.save(director);
    }
}