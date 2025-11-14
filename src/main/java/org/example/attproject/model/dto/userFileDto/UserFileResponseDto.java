package org.example.attproject.model.dto.userFileDto;

import lombok.*;
import org.example.attproject.model.dto.departmentDto.DepartmentResponseDto;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserFileResponseDto {

    private Long id;
    private String originalName;
    private String contentType;
    private long sizeBytes;
    private boolean flagged;
    private Instant createdAt;
    private List<DepartmentResponseDto> departments;
    private String fileName;
    private String description;

    private String imageUrl;          // GET /files/{id}/image üçün absolute URL
    private String imageEtag;         // cache optimizasiyası üçün
    private String thumbnailBase64;

}
