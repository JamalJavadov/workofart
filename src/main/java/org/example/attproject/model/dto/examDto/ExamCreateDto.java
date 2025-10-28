package org.example.attproject.model.dto.examDto;

import lombok.*;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamCreateDto {
    private String name;
    private String description;
    private List<QuestionCreateDto> questions;
}
