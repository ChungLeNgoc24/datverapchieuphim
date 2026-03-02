package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "booking")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
    @Id
    private String id; // Mã đơn hàng (Gửi sang VNPAY làm vnp_TxnRef)

    @Column(name = "booking_date_time")
    private LocalDateTime bookingDateTime;

    @Column(name = "total_price")
    private Double totalPrice;

    @Column(name = "payment_method")
    private String paymentMethod; // "VNPAY" hoặc "CASH"

    @Column(name = "payment_status")
    private Integer paymentStatus; // 0: Chờ, 1: Thành công, 2: Thất bại

    @Column(name = "transaction_id")
    private String transactionId; // Mã vnp_TransactionNo từ VNPAY trả về

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // Một hóa đơn có thể có nhiều vé
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL)
    private List<Ticket> tickets;
}