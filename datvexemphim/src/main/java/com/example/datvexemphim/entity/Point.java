package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "point")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Point {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime date;

    private String description;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    private Integer point; // Số điểm (có thể âm nếu là giao dịch đổi quà)

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;
}