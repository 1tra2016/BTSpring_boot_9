package com.example.demo.service.impl;

import com.example.demo.dto.EmployeeCreateDTO;
import com.example.demo.entity.Department;
import com.example.demo.entity.Employee;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.InvalidFileException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private static final long MAX_SIZE = 10 * 1024 * 1024; // 2MB

    public Employee create(EmployeeCreateDTO dto) {

        // Check department tồn tại
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Phòng ban không tồn tại"));

        // Check email trùng
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email đã được sử dụng");
        }

        // ✔ Tạo employee
        Employee emp = new Employee();
        emp.setFullName(dto.getFullName());
        emp.setEmail(dto.getEmail());
        emp.setPhone(dto.getPhone());
        emp.setSalary(dto.getSalary());
        emp.setDepartment(department);

        return employeeRepository.save(emp);
    }

    public String uploadAvatar(Long id, MultipartFile file) throws IOException {

        //Check employee tồn tại
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nhân viên không tồn tại"));

        // Validate file null
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File không được để trống");
        }

        // Validate size
        if (file.getSize() > MAX_SIZE) {
            throw new InvalidFileException("File vượt quá 10MB");
        }

        //  Validate extension
        String fileName = file.getOriginalFilename();
        if (fileName == null ||
                !(fileName.endsWith(".jpg") || fileName.endsWith(".png") || fileName.endsWith(".jpeg"))) {
            throw new InvalidFileException("Định dạng file không hợp lệ");
        }

        // Tạo tên file unique
        String newFileName = UUID.randomUUID() + "_" + fileName;

        String uploadDir = System.getProperty("user.dir") + "/uploads/";

        // Lưu file
        File dest = new File(uploadDir + newFileName);
        try {
            file.transferTo(dest);
        } catch (Exception e) {
            e.printStackTrace();
            throw new InvalidFileException("Lỗi khi lưu file: " + e.getMessage());
        }

        // Lưu URL vào DB
        emp.setAvatarUrl("/uploads/" + newFileName);
        employeeRepository.save(emp);

        return emp.getAvatarUrl();
    }


}