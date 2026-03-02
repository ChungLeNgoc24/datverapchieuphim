package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "chair")
@Data
public class Chair {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @ManyToOne
    @JoinColumn(name = "chair_type_id")
    private ChairType chairType;
}