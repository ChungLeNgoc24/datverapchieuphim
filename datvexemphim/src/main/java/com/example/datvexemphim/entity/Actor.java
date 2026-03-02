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
@Table(name = "actor")
@ToString // Thêm để hỗ trợ hiển thị dữ liệu khi log
@EqualsAndHashCode // Cần thiết để so sánh các đối tượng trong Set
public class Actor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @ManyToMany(mappedBy = "actors")
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Movie> movies;

    /**
     * FIX: Thêm Constructor này để xử lý lỗi đỏ trong MovieService
     * Giúp tạo nhanh đối tượng Actor từ tên nhập tay ở React: new Actor(name, false)
     */
    public Actor(String name, Boolean isDelete) {
        this.name = name;
        this.isDelete = isDelete;
    }
}