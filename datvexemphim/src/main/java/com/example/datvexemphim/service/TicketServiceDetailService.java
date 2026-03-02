package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.BillResponseDTO;
import com.example.datvexemphim.dto.TicketServiceDetailDTO;
import com.example.datvexemphim.entity.FoodService;
import com.example.datvexemphim.entity.Ticket;
import com.example.datvexemphim.entity.TicketServiceDetail;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.FoodServiceRepository;
import com.example.datvexemphim.repository.TicketRepository;
import com.example.datvexemphim.repository.TicketServiceDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TicketServiceDetailService {

    @Autowired
    private TicketServiceDetailRepository detailRepository;

    @Autowired
    private FoodServiceRepository foodServiceRepository;

    @Autowired
    private TicketRepository ticketRepository;

    /**
     * Lưu danh sách bắp nước đi kèm cho một vé cụ thể
     */
    @Transactional
    public void saveTicketServices(String ticketId, List<TicketServiceDetailDTO> dtos) {
        // 1. Kiểm tra vé có tồn tại không
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new AppException("Không tìm thấy vé ID: " + ticketId));

        // 2. Map DTO sang Entity và kiểm tra sự tồn tại của món ăn trong menu
        List<TicketServiceDetail> details = dtos.stream().map(dto -> {
            FoodService fs = foodServiceRepository.findById(dto.getServiceId())
                    .orElseThrow(() -> new AppException("Dịch vụ ăn uống ID " + dto.getServiceId() + " không tồn tại!"));

            return TicketServiceDetail.builder()
                    .ticket(ticket)
                    .foodService(fs)
                    .quantity(dto.getQuantity())
                    .build();
        }).collect(Collectors.toList());

        // 3. Lưu vào bảng trung gian ticket_service
        detailRepository.saveAll(details);
    }

    /**
     * Lấy danh sách các món đã đặt theo mã vé
     */
    public List<TicketServiceDetail> getDetailsByTicket(String ticketId) {
        return detailRepository.findByTicketId(ticketId);
    }

    public BillResponseDTO calculateFullBill(String ticketId) {
        // 1. Lấy thông tin vé (tiền ghế)
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new AppException("Không tìm thấy vé!"));

        // 2. Lấy danh sách bắp nước đã đặt
        List<TicketServiceDetail> foodDetails = detailRepository.findByTicketId(ticketId);

        // 3. Tính tổng tiền bắp nước
        double foodTotal = foodDetails.stream()
                .mapToDouble(d -> d.getQuantity() * d.getFoodService().getPrice())
                .sum();

        // 4. Chuyển đổi sang DTO để hiển thị
        List<BillResponseDTO.FoodItemDTO> foodItems = foodDetails.stream()
                .map(d -> new BillResponseDTO.FoodItemDTO(
                        d.getFoodService().getName(),
                        d.getQuantity(),
                        d.getFoodService().getPrice()
                )).collect(Collectors.toList());

        return BillResponseDTO.builder()
                .ticketId(ticketId)
                .seatPrice(ticket.getPrice())
                .foodTotalPrice(foodTotal)
                .finalTotal(ticket.getPrice() + foodTotal)
                .foods(foodItems)
                .build();
    }
}