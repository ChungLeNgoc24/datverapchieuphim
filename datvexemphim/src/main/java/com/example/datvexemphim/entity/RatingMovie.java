package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rating_movie")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class RatingMovie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    private Double rating; // Điểm số (ví dụ: 1.0 đến 5.0)

    private String username; // Tên người đánh giá

    @ManyToOne
    @JoinColumn(name = "movie_id")
    private Movie movie;
}