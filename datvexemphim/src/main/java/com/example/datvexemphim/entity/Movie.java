package com.example.datvexemphim.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "movie")
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String image;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    private String language;
    private String name;

    @Column(name = "start_day")
    private LocalDateTime startDay;

    private String status;

    @Column(name = "time_amount")
    private String timeAmount;

    private String trailer;

    // --- NGẮT VÒNG LẶP VÀ QUẢN LÝ QUAN HỆ ---

    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL)
    @JsonIgnore // Ngắt vòng lặp Movie -> ShowTime -> Movie
    private Set<ShowTime> showTimes;

    /**
     * Hãng sản xuất: Quan hệ N-1
     * CascadeType.MERGE giúp liên kết với Studio đã tồn tại hoặc tạo mới nếu cần
     */
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "movie_studio_id")
    @JsonIgnoreProperties("movies")
    private MovieStudio movieStudio;

    /**
     * Đạo diễn: Quan hệ N-N qua bảng movie_director
     */
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "movie_director",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "director_id")
    )
    @JsonIgnoreProperties("movies")
    private Set<Director> directors = new HashSet<>();

    /**
     * Diễn viên: Quan hệ N-N qua bảng movie_actor
     */
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "movie_actor",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "actor_id")
    )
    @JsonIgnoreProperties("movies")
    private Set<Actor> actors = new HashSet<>();

    /**
     * Thể loại: Quan hệ N-N qua bảng movie_and_type
     */
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "movie_and_type",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "movie_type_id")
    )
    @JsonIgnoreProperties("movies")
    private Set<MovieType> movieTypes = new HashSet<>();
}