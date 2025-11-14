package org.example.attproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.departmentDto.DepartmentResponseDto;
import org.example.attproject.model.mapper.DepartmentMapper;
import org.example.attproject.repository.DepartmentRepository;
import org.example.attproject.service.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/department")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentService departmentService;
    private final DepartmentMapper departmentMapper;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all-departments")
    public ResponseEntity<List<DepartmentResponseDto>>  getAllDepartments()
    {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }



}
