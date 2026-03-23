package com.example.demo.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.demo.dto.CandidateApplyDTO;
import com.example.demo.entity.Candidate;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.InvalidFileException;
import com.example.demo.repository.CandidateRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CandidateServiceImpl {

    private final CandidateRepository candidateRepository;
    private final Cloudinary cloudinary;

    @Transactional
    public Candidate apply(CandidateApplyDTO dto) {
        if(candidateRepository.existsByEmail(dto.getEmail())) throw new DuplicateResourceException("Email đã tồn tại");

        MultipartFile file = dto.getCvFile();

        // Validate file
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("CV không được để trống");
        }


        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.toLowerCase().endsWith(".pdf")) {
            throw new InvalidFileException("Chỉ chấp nhận file PDF");
        }

        try {
            // ===== Upload lên Cloudinary =====
            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "auto" // cho phép PDF
                    )
            );

            System.out.println(uploadResult);

            String fileUrl = uploadResult.get("secure_url").toString();

            // ===== Save DB =====
            Candidate candidate = new Candidate();
            candidate.setName(dto.getName());
            candidate.setEmail(dto.getEmail());
            candidate.setCvUrl(fileUrl);

            return candidateRepository.save(candidate);

        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi upload CV");
        }
    }
}