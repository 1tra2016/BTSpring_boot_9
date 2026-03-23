package com.example.demo.controller;

import com.cloudinary.Cloudinary;
import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.CandidateApplyDTO;
import com.example.demo.entity.Candidate;
import com.example.demo.service.impl.CandidateServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateServiceImpl service;
    private final Cloudinary cloudinary;


    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<Candidate>> apply(@ModelAttribute @Valid CandidateApplyDTO dto) {
        return ResponseEntity.ok(ApiResponse.success(service.apply(dto), "Nộp hồ sơ thành công"));
    }
}