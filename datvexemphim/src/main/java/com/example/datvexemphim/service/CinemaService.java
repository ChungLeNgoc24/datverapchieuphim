package com.example.datvexemphim.service;

import com.example.datvexemphim.entity.Cinema;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.CinemaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CinemaService {

    @Autowired
    private CinemaRepository cinemaRepository;

    // USER & ADMIN: Lấy tất cả rạp đang hoạt động
    public List<Cinema> getAll() {
        return cinemaRepository.findByIsDeleteFalse();
    }

    // Lấy chi tiết 1 rạp
    public Cinema getById(Integer id) {
        // Sử dụng filter ngay trên Optional để đảm bảo rạp chưa bị xóa
        return cinemaRepository.findById(id)
                .filter(c -> !c.getIsDelete())
                .orElseThrow(() -> new AppException("Không tìm thấy rạp hoặc rạp đã ngừng hoạt động (ID: " + id + ")"));
    }

    // ADMIN: Tạo rạp mới
    @Transactional
    public Cinema create(Cinema cinema) {
        // Reset ID về null để đảm bảo Hibernate thực hiện INSERT thay vì UPDATE nếu Client gửi kèm ID
        cinema.setId(null);
        cinema.setIsDelete(false);
        return cinemaRepository.save(cinema);
    }

    // ADMIN: Cập nhật thông tin rạp
    @Transactional
    public Cinema update(Integer id, Cinema details) {
        Cinema cinema = getById(id); // Tận dụng hàm getById đã kiểm tra isDelete

        // Chỉ cập nhật nếu dữ liệu mới không trống
        if (details.getName() != null) cinema.setName(details.getName());
        if (details.getAddress() != null) cinema.setAddress(details.getAddress());
        if (details.getPhoneNumber() != null) cinema.setPhoneNumber(details.getPhoneNumber());
        if (details.getImage() != null) cinema.setImage(details.getImage());

        return cinemaRepository.save(cinema);
    }

    // ADMIN: Xóa mềm rạp
    @Transactional
    public void delete(Integer id) {
        Cinema cinema = getById(id);
        cinema.setIsDelete(true);
        cinemaRepository.save(cinema);
    }
}