package com.example.datvexemphim.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "customer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @Column(length = 45)
    private String id; // Mã khách hàng tự sinh hoặc UUID

    @Column(name = "full_name")
    private String fullName;

    private String address;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Temporal(TemporalType.TIMESTAMP) // Khớp với DATETIME(6) trong SQL của bạn
    private Date birthday;

    @Column(name = "card_id")
    private String cardId;

    private String email;

    private Boolean gender;

    @Builder.Default
    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @Column(name = "phone_number", length = 45)
    private String phoneNumber;

    /**
     * FIX: Quan hệ 1-1 với Account
     * Sử dụng @JsonIgnore để tránh vòng lặp vô tận khi trả về JSON.
     */
    @OneToOne
    @JoinColumn(name = "username", referencedColumnName = "username") // Khóa ngoại trỏ về Account
    @JsonIgnore
    private Account account;
}