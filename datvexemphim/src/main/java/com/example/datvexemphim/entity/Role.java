package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "role")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Khớp với AUTO_INCREMENT
    private Integer id;

    @Column(name = "name", length = 255)
    private String name;

    @Builder.Default
    @Column(name = "is_delete")
    private Boolean isDelete = false;

    // Chuyển sang OneToMany trỏ tới bảng trung gian để kiểm soát ID tự tăng
    @OneToMany(mappedBy = "role")
    private List<AccountRole> accountRoles;
}