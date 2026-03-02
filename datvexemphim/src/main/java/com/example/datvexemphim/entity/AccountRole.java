package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "account_role")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@ToString(exclude = {"account", "role"})
public class AccountRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Builder.Default
    @Column(name = "is_delete", nullable = false)
    private Boolean isDelete = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "username",
            referencedColumnName = "username",
            nullable = false,
            insertable = true,
            updatable = false
    )
    private Account account;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(
            name = "role_id",
            referencedColumnName = "id",
            nullable = false,
            insertable = true,
            updatable = false
    )
    private Role role;
}