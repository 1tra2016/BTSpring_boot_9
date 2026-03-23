package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.EmployeeCreateDTO;
import com.example.demo.entity.Employee;
import com.example.demo.service.impl.EmployeeServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeServiceImpl service;

    @PostMapping
    public ApiResponse<Employee> create(@Valid @RequestBody EmployeeCreateDTO dto) {
        return ApiResponse.success(service.create(dto), "Tạo nhân viên thành công");
    }
}