package org.example.attproject.model.dto.roleDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleCreateDto {
    @NotBlank(message = "Rol adı tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Rol adında təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String role;

    @PositiveOrZero(message = "Üst rol ID-si mənfi ola bilməz.")
    private long parentRoleId;
}
