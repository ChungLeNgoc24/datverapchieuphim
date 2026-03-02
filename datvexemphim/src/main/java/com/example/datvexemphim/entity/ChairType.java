package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "chair_type")
@Data
public class ChairType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "chairType")
    @JsonIgnore // Tránh vòng lặp khi FE lấy loại ghế mà lôi theo cả nghìn con ghế
    private List<Chair> chairs;
}
