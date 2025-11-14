package org.example.attproject.model.dto.roleDto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponseDto {
    private long id;
    private String role;
    private RoleResponseDto parentRole;
}
