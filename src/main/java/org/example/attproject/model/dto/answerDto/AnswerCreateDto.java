package org.example.attproject.model.dto.answerDto;

import lombok.*;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;
import org.example.attproject.model.entity.Question;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerCreateDto {
    private String answer;
    private Boolean isCorrect;
    private QuestionCreateDto question;
}
