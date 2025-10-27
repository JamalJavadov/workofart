package org.example.attproject.model.dto.questionDto;

import lombok.*;
import org.example.attproject.model.dto.answerDto.AnswerCreateDto;

import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionCreateDto {
    private String question;
    private List<AnswerCreateDto> answers;
}
