package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "room")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    private String screen;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cinema_id")
    private Cinema cinema;

    @Builder.Default
    @Column(name = "is_delete", columnDefinition = "BIT(1) DEFAULT 0")
    private Boolean isDelete = false;

    @PrePersist
    protected void onCreate() {
        if (this.isDelete == null) this.isDelete = false;
    }
}