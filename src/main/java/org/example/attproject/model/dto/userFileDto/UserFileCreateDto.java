package org.example.attproject.model.dto.userFileDto;

import lombok.*;
import org.example.attproject.model.entity.Department;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserFileCreateDto {

    private List<Long> departmentIds;

    private String fileName;
    private String description;

}
