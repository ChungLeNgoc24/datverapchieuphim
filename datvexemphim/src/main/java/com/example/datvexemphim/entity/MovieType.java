package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "movie_type")
public class MovieType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @ManyToMany(mappedBy = "movieTypes")
    @JsonIgnore
    private Set<Movie> movies;

    // FIX: Thêm Constructor này để xử lý lỗi đỏ trong MovieService
    public MovieType(String name, Boolean isDelete) {
        this.name = name;
        this.isDelete = isDelete;
    }
}