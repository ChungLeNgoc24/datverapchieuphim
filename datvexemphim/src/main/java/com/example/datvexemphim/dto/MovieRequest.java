package com.example.datvexemphim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;
import java.time.LocalDateTime;

@Data
public class MovieRequest {
    private Integer id; // Dùng khi update (có thể null khi tạo mới)

    @NotBlank(message = "Tên phim không được để trống")
    @Size(max = 255, message = "Tên phim không được dài quá 255 ký tự")
    private String name;

    @NotBlank(message = "Ảnh phim không được để trống")
    private String image;

    @NotBlank(message = "Ngôn ngữ không được để trống")
    private String language;

    @NotBlank(message = "Mô tả phim không được để trống")
    private String description;

    @NotBlank(message = "Trạng thái phim không được để trống")
    private String status;

    @NotNull(message = "Thời lượng phim không được để trống")
    private String timeAmount;

    private String trailer;

    @NotNull(message = "Ngày khởi chiếu không được để trống")
    private LocalDateTime startDay;

    // --- CÁC TRƯỜNG NHẬN DỮ LIỆU TỪ REACT (PAYLOAD) ---

    // 1. Hãng sản xuất (Nhận String từ FE)
    private String movieStudioName;

    // 2. Thể loại (Nhận danh sách String nhập tay từ FE)
    // Validate @NotEmpty để tránh lỗi "Phim phải có ít nhất một thể loại"
    @NotEmpty(message = "Phim phải có ít nhất một thể loại")
    private List<String> typeNames;

    // 3. Đạo diễn (Danh sách String)
    private List<String> directorNames;

    // 4. Diễn viên (Danh sách String)
    private List<String> actorNames;

    // --- GIỮ LẠI CÁC TRƯỜNG ID ĐỂ KHÔNG LỖI VALIDATION CŨ (NẾU CẦN) ---
    private List<Integer> directorIds;
    private List<Integer> actorIds;

    // Tạm thời để mặc định hoặc FE gửi [1] để thỏa mãn @NotEmpty cũ
    private List<Integer> typeIds;
    private Integer movieStudioId;
}