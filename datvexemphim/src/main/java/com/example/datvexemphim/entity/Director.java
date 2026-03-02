package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Set;

@Entity
@Table(name = "director")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString // Thêm ToString để hỗ trợ debug nhưng cần Exclude các Set quan hệ
@EqualsAndHashCode // Thêm để so sánh object chuẩn xác
public class Director {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @ManyToMany(mappedBy = "directors")
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<Movie> movies;

    /**
     * FIX: Thêm Constructor này để xử lý lỗi đỏ trong MovieService
     * Giúp MovieService có thể tạo nhanh đối tượng Director từ tên nhập tay ở React:
     * new Director(name, false)
     */
    public Director(String name, Boolean isDelete) {
        this.name = name;
        this.isDelete = isDelete;
    }
}