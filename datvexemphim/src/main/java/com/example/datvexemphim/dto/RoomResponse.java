package com.example.datvexemphim.dto;

import lombok.Data;

@Data
public class RoomResponse {
    private Integer id;
    private String name;
    private String screen;
    private Integer cinemaId;
    private String cinemaName;
}