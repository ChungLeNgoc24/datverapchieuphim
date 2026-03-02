package com.example.datvexemphim.repository;

import com.example.datvexemphim.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, String> {

    // 1. Kiểm tra ghế đã có người đặt chưa
    @Query("SELECT COUNT(t) > 0 FROM Ticket t " +
            "WHERE t.showTime.id = :showtimeId " +
            "AND t.chairRoom.id = :chairRoomId " +
            "AND t.status != 0 " +
            "AND t.isDelete = false")
    boolean isSeatOccupied(@Param("showtimeId") Integer showtimeId,
                           @Param("chairRoomId") Integer chairRoomId);

    // 2. Lấy lịch sử đặt vé của khách hàng thông qua bảng Booking
    // FIX: Truy xuất qua t.booking.customer.id và sắp xếp theo t.booking.bookingDateTime
    @Query("SELECT t FROM Ticket t WHERE t.booking.customer.id = :customerId " +
            "AND t.isDelete = false ORDER BY t.booking.bookingDateTime DESC")
    Page<Ticket> findHistoryByCustomerId(@Param("customerId") String customerId, Pageable pageable);

    // 3. Lấy danh sách vé theo suất chiếu
    List<Ticket> findByShowTimeIdAndStatusNotAndIsDeleteFalse(Integer showtimeId, Integer status);

    // 4. Tìm một vé cụ thể
    Optional<Ticket> findByIdAndIsDeleteFalse(String id);

    // 5. Thống kê doanh thu theo phim (Trạng thái 1 là đã thanh toán/confirmed)
    @Query("SELECT COALESCE(SUM(t.price), 0.0) FROM Ticket t " +
            "WHERE t.showTime.movie.id = :movieId " +
            "AND t.status = 1 " +
            "AND t.isDelete = false")
    Double calculateRevenueByMovie(@Param("movieId") Integer movieId);

    // 6. Admin: Tìm kiếm vé qua thông tin Booking và Customer
    // FIX: Tìm theo t.id, t.booking.customer.fullName hoặc t.booking.customer.phoneNumber
    @Query("SELECT t FROM Ticket t WHERE t.isDelete = false AND (" +
            "t.id LIKE %:search% OR " +
            "t.booking.customer.fullName LIKE %:search% OR " +
            "t.booking.customer.phoneNumber LIKE %:search%)")
    Page<Ticket> findAllWithSearch(@Param("search") String search, Pageable pageable);

    // 7. Lấy tất cả vé chưa xóa cho Admin
    Page<Ticket> findAllByIsDeleteFalse(Pageable pageable);
}