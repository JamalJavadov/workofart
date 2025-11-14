package org.example.attproject.model.dto.departmentDto;

import jakarta.persistence.*;
import lombok.*;
import org.example.attproject.model.entity.Department;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponseDto {
    private Long id;

    private String name;

    private DepartmentResponseDto parentDepartment;
}
