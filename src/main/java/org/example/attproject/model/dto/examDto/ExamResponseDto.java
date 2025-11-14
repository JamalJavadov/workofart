package org.example.attproject.model.dto.examDto;

import lombok.*;
import org.example.attproject.model.dto.questionDto.QuestionResponseDto;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamResponseDto {
    private long id;
    private String name;
    private String description;
    private List<QuestionResponseDto> questions;
}
