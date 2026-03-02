package com.example.datvexemphim.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "employee")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {
    @Id
    @Column(length = 45)
    private String id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Temporal(TemporalType.DATE)
    private Date birthday;

    private String address;

    @Column(name = "card_id", unique = true)
    private String cardId;

    @Column(unique = true)
    private String email;

    @Column(name = "phone_number", length = 45)
    private String phoneNumber;

    private String image;

    private Boolean gender;

    @Builder.Default
    @Column(name = "is_activated")
    private Boolean isActivated = true;

    @Builder.Default
    @Column(name = "is_delete")
    private Boolean isDelete = false;

    @OneToOne
    @JoinColumn(name = "username", referencedColumnName = "username")
    private Account account;

    @ManyToOne
    @JoinColumn(name = "position_id")
    private Position position;
}