package org.example.attproject.model.dto.questionDto;

import lombok.*;
import org.example.attproject.model.dto.answerDto.AnswerResponseDto;
import org.example.attproject.model.entity.Answer;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuestionResponseDto {
    private long id;
    private long examId;
    private String question;
    private List<AnswerResponseDto> answers;
}
