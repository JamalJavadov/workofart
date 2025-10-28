package org.example.attproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.examDto.ExamCreateDto;
import org.example.attproject.model.dto.examDto.ExamResponseDto;
import org.example.attproject.service.ExamService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/exam")
public class ExamController {
    private final ExamService examService;

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/create")
    public ResponseEntity<ExamResponseDto>  create(@RequestBody ExamCreateDto examCreateDto){
        return ResponseEntity.ok(examService.createExam(examCreateDto));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/get-all-exams")
    public ResponseEntity<List<ExamResponseDto>> getExams(){
        return ResponseEntity.ok(examService.getExams());
    }

}
