package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ticket_service")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TicketServiceDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private Integer quantity;

    @ManyToOne
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;

    @ManyToOne
    @JoinColumn(name = "service_id")
    private FoodService foodService; // Liên kết tới bảng service (FoodService)
}