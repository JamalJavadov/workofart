package org.example.attproject.controller;

import jakarta.validation.constraints.Positive;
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

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<ExamResponseDto>  create(@RequestBody ExamCreateDto examCreateDto){
        return ResponseEntity.ok(examService.createExam(examCreateDto));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/get-all-exams")
    public ResponseEntity<List<ExamResponseDto>> getExams(){
        return ResponseEntity.ok(examService.getExams());
    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable @Positive long id) {
        examService.deleteExam(id);
        return ResponseEntity.noContent().build();
    }
}
