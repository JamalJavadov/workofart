package org.example.attproject.model.dto.attUserDto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttUserMiniResponseDto {
    private Long id;
    private String userNameAtt;
}
