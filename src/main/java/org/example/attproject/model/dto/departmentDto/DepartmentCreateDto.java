package org.example.attproject.model.dto.departmentDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentCreateDto {
    @NotBlank(message = "Departament adı tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Departament adında təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String name;

    @PositiveOrZero(message = "Üst departament ID-si mənfi ola bilməz.")
    private long parentDepartmentId;
}
