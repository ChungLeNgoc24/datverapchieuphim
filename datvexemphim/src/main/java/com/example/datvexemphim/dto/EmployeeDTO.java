package com.example.datvexemphim.dto;

import lombok.*;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {
    private String id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String address;
    private String cardId;
    private Date birthday;
    private String image;
    private Boolean gender;
    private String username;
    private Integer positionId;

    private String positionName;
    private Boolean isActivated;
}