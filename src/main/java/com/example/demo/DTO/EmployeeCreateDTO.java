package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class EmployeeCreateDTO {

    @NotBlank(message = "Tên không được để trống")
    private String fullName;

    @Email(message = "Email không đúng định dạng")
    @NotBlank(message = "Email không được để trống")
    private String email;

    @Pattern(
            regexp = "^(03|05|07|08|09)[0-9]{8}$",
            message = "Số điện thoại không hợp lệ"
    )
    private String phone;

    @Min(value = 5000000, message = "Lương phải >= 5.000.000")
    private Long salary;

    @NotNull(message = "Phòng ban không được để trống")
    private Long departmentId;
}