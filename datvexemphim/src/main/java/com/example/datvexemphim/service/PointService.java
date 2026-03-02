package com.example.datvexemphim.service;

import com.example.datvexemphim.dto.PointDTO;
import com.example.datvexemphim.entity.Customer;
import com.example.datvexemphim.entity.Point;
import com.example.datvexemphim.exception.AppException;
import com.example.datvexemphim.repository.CustomerRepository;
import com.example.datvexemphim.repository.PointRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PointService {

    @Autowired private PointRepository pointRepository;
    @Autowired private CustomerRepository customerRepository;

    public List<Point> getHistoryByCustomer(String customerId) {
        return pointRepository.findByCustomerIdAndIsDeleteFalseOrderByDateDesc(customerId);
    }

    public Integer getCurrentTotalPoint(String customerId) {
        Integer total = pointRepository.getTotalPointByCustomerId(customerId);
        return (total != null) ? total : 0;
    }

    @Transactional
    public Point addPoint(PointDTO dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new AppException("Không tìm thấy khách hàng!"));

        Point pointEntry = Point.builder()
                .customer(customer)
                .point(dto.getPoint())
                .description(dto.getDescription())
                .date(LocalDateTime.now())
                .isDelete(false)
                .build();

        return pointRepository.save(pointEntry);
    }
}