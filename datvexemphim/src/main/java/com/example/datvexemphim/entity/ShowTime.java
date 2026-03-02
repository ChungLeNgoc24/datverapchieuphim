/*
package com.example.datvexemphim.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "show_time")
public class ShowTime {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime date;

    @Column(name = "start_time")
    private String startTime;

    @Column(name = "end_time")
    private String endTime;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @Column(name = "sold_out")
    private Boolean soldOut = false;

    // Trong file ShowTime.java
    @ManyToOne
    @JoinColumn(name = "movie_id")
    @JsonIgnoreProperties({"showTimes", "actors", "directors", "movieTypes"}) // Chặn vòng lặp từ Suất chiếu quay lại các List của Movie
    private Movie movie;

    @ManyToOne
    @JoinColumn(name = "room_id")
    @JsonIgnoreProperties("showTimes") // Chặn vòng lặp từ Room quay lại ShowTimes
    private Room room;
}*/
package com.example.datvexemphim.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "show_time")
public class ShowTime {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime date;

    @Column(name = "start_time")
    private String startTime;

    @Column(name = "end_time")
    private String endTime;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @Column(name = "sold_out")
    private Boolean soldOut = false;

    @ManyToOne
    @JoinColumn(name = "movie_id")
    // Quan trọng: Chỉ lấy thông tin cơ bản của phim, không lấy lại danh sách suất chiếu
    @JsonIgnoreProperties({"showTimes", "actors", "directors", "movieTypes", "description"})
    private Movie movie;

    @ManyToOne
    @JoinColumn(name = "room_id")
    @JsonIgnoreProperties("showTimes")
    private Room room;
}