package org.example.attproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.examResultDto.ExamResultCreateDto;
import org.example.attproject.model.dto.examResultDto.ExamResultResponseDto;
import org.example.attproject.service.ExamResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/exam-result")
public class ExamResultController {

    private final ExamResultService examResultService;
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/create")
    public ResponseEntity<ExamResultResponseDto> create(@RequestBody ExamResultCreateDto examResultCreateDto){
        return ResponseEntity.ok(examResultService.createExamResult(examResultCreateDto));
    }

    @GetMapping("/exam-results/{userid}/{examid}")
    public ResponseEntity<List<ExamResultResponseDto>> getResult(@PathVariable long userid,@PathVariable long examid){
        return ResponseEntity.ok(examResultService.getUserExamResultsById(userid,examid));
    }
}
