package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.BookingRequestDTO;
import com.example.datvexemphim.entity.*;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired private BookingRepository bookingRepository;
    @Autowired private TicketRepository ticketRepository;
    @Autowired private ShowTimeRepository showTimeRepository;
    @Autowired private ChairRoomRepository chairRoomRepository;
    @Autowired private CustomerRepository customerRepository;

    private String getSeatName(ChairRoom chairRoom) {
        if (chairRoom == null || chairRoom.getChair() == null) return "N/A";
        return chairRoom.getChair().getName();
    }

    /**
     * Giữ chỗ tạm thời (Hold)
     */
    @Transactional
    public void holdSeats(BookingRequestDTO dto) {
        // 1. Sắp xếp ID để tránh Deadlock khi nhiều người cùng giữ ghế một lúc
        List<Integer> sortedIds = dto.getChairRoomIds().stream().sorted().collect(Collectors.toList());

        List<String> busySeats = new ArrayList<>();
        List<ChairRoom> chairsToHold = new ArrayList<>();

        for (Integer crId : sortedIds) {
            ChairRoom chairRoom = chairRoomRepository.findById(crId)
                    .orElseThrow(() -> new AppException("Không tìm thấy ghế ID: " + crId));

            // Kiểm tra ghế đã đặt (1) hoặc đang được giữ bởi người khác (2) trong vòng 10p
            boolean isHeldByOthers = chairRoom.getStatus() == 2 &&
                    chairRoom.getHoldTime() != null &&
                    chairRoom.getHoldTime().isAfter(LocalDateTime.now().minusMinutes(10));

            if (chairRoom.getStatus() == 1 || isHeldByOthers) {
                busySeats.add(getSeatName(chairRoom));
            } else {
                chairRoom.setStatus(2); // Đang giữ chỗ
                chairRoom.setHoldTime(LocalDateTime.now());
                chairsToHold.add(chairRoom);
            }
        }

        if (!busySeats.isEmpty()) {
            throw new AppException("Ghế [" + String.join(", ", busySeats) + "] hiện không khả dụng!");
        }

        // 2. Lưu hàng loạt để tối ưu hiệu năng
        chairRoomRepository.saveAll(chairsToHold);
    }

    /**
     * Xác nhận thanh toán và KHÓA GHẾ vĩnh viễn
     */
    @Transactional
    public Booking confirmBooking(BookingRequestDTO dto) {
        if (dto.getChairRoomIds() == null || dto.getChairRoomIds().isEmpty()) {
            throw new AppException("Vui lòng chọn ít nhất một ghế!");
        }

        // 1. Sắp xếp ID ghế tăng dần để TRÁNH DEADLOCK tuyệt đối giữa các Transaction
        List<Integer> sortedIds = dto.getChairRoomIds().stream()
                .sorted()
                .collect(Collectors.toList());

        ShowTime showTime = showTimeRepository.findById(dto.getShowtimeId())
                .orElseThrow(() -> new AppException("Suất chiếu không tồn tại!"));

        // Tìm khách hàng theo ID thực tế (UUID) đã fix ở AuthController
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new AppException("Khách hàng không tồn tại!"));

        // 2. Tạo hóa đơn Booking (Hóa đơn cha)
        Booking booking = Booking.builder()
                .id("BILL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .bookingDateTime(LocalDateTime.now())
                .totalPrice(dto.getTotalPrice())
                .paymentMethod(dto.getPaymentMethod())
                .paymentStatus(1) // Đã thanh toán
                .transactionId(dto.getTransactionId())
                .customer(customer)
                .isDelete(false)
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        List<Ticket> ticketsToSave = new ArrayList<>();
        List<ChairRoom> chairsToUpdate = new ArrayList<>();
        double unitPrice = dto.getTotalPrice() / sortedIds.size();

        for (Integer crId : sortedIds) {
            ChairRoom chairRoom = chairRoomRepository.findById(crId)
                    .orElseThrow(() -> new AppException("Ghế không tồn tại!"));

            // Tạo Ticket lẻ
            Ticket ticket = Ticket.builder()
                    .id("TIK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                    .price(unitPrice)
                    .status(1) // Đã xác nhận
                    .isDelete(false)
                    .showTime(showTime)
                    .chairRoom(chairRoom)
                    .booking(savedBooking)
                    .build();
            ticketsToSave.add(ticket);

            // Cập nhật trạng thái ghế sang 'Đã đặt'
            chairRoom.setStatus(1);
            chairRoom.setHoldTime(null);
            chairsToUpdate.add(chairRoom);
        }

        // 3. Thực hiện lưu theo lô (Batch Update) để giải phóng LOCK nhanh nhất có thể
        chairRoomRepository.saveAll(chairsToUpdate);
        ticketRepository.saveAll(ticketsToSave);

        return savedBooking;
    }

    @Transactional
    public void cancelTicket(String ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new AppException("Không tìm thấy vé: " + ticketId));

        ticket.setIsDelete(true);
        ticket.setStatus(0);
        ticketRepository.save(ticket);

        ChairRoom chairRoom = ticket.getChairRoom();
        if (chairRoom != null) {
            chairRoom.setStatus(0); // Trống
            chairRoom.setHoldTime(null);
            chairRoomRepository.save(chairRoom);
        }
    }

    public List<Ticket> getTicketsByCustomer(String customerId) {
        return ticketRepository.findHistoryByCustomerId(customerId, Pageable.unpaged()).getContent();
    }
}