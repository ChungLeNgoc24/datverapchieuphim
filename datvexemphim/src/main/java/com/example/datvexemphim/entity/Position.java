package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "position")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Position {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "is_delete")
    private Boolean isDelete = false;
}