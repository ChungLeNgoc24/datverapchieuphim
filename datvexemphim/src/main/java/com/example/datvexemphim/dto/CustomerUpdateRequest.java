package com.example.datvexemphim.dto;

import lombok.Data;
import java.util.Date;

@Data
public class CustomerUpdateRequest {
    private String fullName;
    private String email;
    private String phoneNumber;
    private String address;
    private Date birthday;
    private String cardId;
    private Boolean gender;
}