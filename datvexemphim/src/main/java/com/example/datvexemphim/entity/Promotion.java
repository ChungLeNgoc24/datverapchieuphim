package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "promotion")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Promotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "condition_promotion", columnDefinition = "TEXT")
    private String conditionPromotion; // Điều kiện áp dụng

    @Column(columnDefinition = "TEXT")
    private String content; // Nội dung chi tiết

    @Column(columnDefinition = "TEXT")
    private String description;

    @Lob // Đánh dấu là dữ liệu lớn
    @Column(name = "image", columnDefinition = "LONGTEXT") // Ép kiểu LONGTEXT trong MySQL
    private String image;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    private String location; // Địa điểm áp dụng (vd: Toàn quốc hoặc cụm rạp cụ thể)

    private String name;

    private String time; // Thời gian diễn ra (vd: 01/01 - 31/01)

    private String title;
}