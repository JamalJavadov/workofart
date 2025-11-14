package org.example.attproject.model.mapper;

import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.departmentDto.DepartmentCreateDto;
import org.example.attproject.model.dto.departmentDto.DepartmentResponseDto;
import org.example.attproject.model.entity.Department;
import org.example.attproject.service.RoleLookupService;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-05T11:53:46+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class DepartmentMapperImpl implements DepartmentMapper {

    @Override
    public Department toEntity(DepartmentCreateDto dto, RoleLookupService roleLookup) {
        if ( dto == null ) {
            return null;
        }

        Department.DepartmentBuilder department = Department.builder();

        department.name( dto.getName() );

        department.parentDepartment( roleLookup.getDepartment(dto.getParentDepartmentId()) );

        return department.build();
    }

    @Override
    public DepartmentResponseDto toDto(Department department) {
        if ( department == null ) {
            return null;
        }

        DepartmentResponseDto.DepartmentResponseDtoBuilder departmentResponseDto = DepartmentResponseDto.builder();

        departmentResponseDto.id( department.getId() );
        departmentResponseDto.name( department.getName() );
        departmentResponseDto.parentDepartment( toDto( department.getParentDepartment() ) );

        return departmentResponseDto.build();
    }
}
