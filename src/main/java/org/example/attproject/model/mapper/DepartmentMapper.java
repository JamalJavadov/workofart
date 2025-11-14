package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.departmentDto.DepartmentCreateDto;
import org.example.attproject.model.dto.departmentDto.DepartmentResponseDto;
import org.example.attproject.model.entity.Department;
import org.example.attproject.service.RoleLookupService;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    @Mapping(target = "parentDepartment", expression = "java(roleLookup.getDepartment(dto.getParentDepartmentId()))")
    Department toEntity(DepartmentCreateDto dto, @Context RoleLookupService roleLookup);

    DepartmentResponseDto toDto(Department department);
}
