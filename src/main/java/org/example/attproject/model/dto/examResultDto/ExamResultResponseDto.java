package org.example.attproject.model.dto.examResultDto;

import lombok.*;
import org.example.attproject.model.dto.answerDto.AnswerResponseDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.dto.examDto.ExamResponseDto;
import org.example.attproject.model.dto.questionDto.QuestionResponseDto;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResultResponseDto {

    private AttUserResponseDto attUser;


    private ExamResponseDto exam;


    private QuestionResponseDto question;


    private AnswerResponseDto answer;
}
