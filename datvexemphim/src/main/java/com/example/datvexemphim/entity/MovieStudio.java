package com.example.datvexemphim.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "movie_studio")
public class MovieStudio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @OneToMany(mappedBy = "movieStudio")
    @JsonIgnore
    @ToString.Exclude
    private Set<Movie> movies;

    /**
     * FIX: Thêm Constructor này để xử lý lỗi đỏ trong MovieService
     * Giúp tạo nhanh đối tượng Studio khi nhận tên hãng phim nhập tay từ React.
     */
    public MovieStudio(String name, Boolean isDelete) {
        this.name = name;
        this.isDelete = isDelete;
    }
}