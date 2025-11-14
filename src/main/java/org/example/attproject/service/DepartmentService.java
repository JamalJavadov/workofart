package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.departmentDto.DepartmentCreateDto;
import org.example.attproject.model.dto.departmentDto.DepartmentResponseDto;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.mapper.DepartmentMapper;
import org.example.attproject.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final RoleLookupService roleLookupService;

    public DepartmentResponseDto getById(long id) {
        return departmentRepository.findById(id).map(departmentMapper::toDto).orElseThrow(()->new RuntimeException("Department not found"));
    }

    public List<DepartmentResponseDto> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(departmentMapper::toDto)
                .toList();
    }

    public DepartmentResponseDto create(DepartmentCreateDto departmentCreateDto) {
        Department department = departmentMapper.toEntity(departmentCreateDto,roleLookupService);
        return departmentMapper.toDto(departmentRepository.save(department));
    }
}
