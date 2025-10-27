package org.example.attproject.model.dto.answerDto;

import lombok.*;
import org.mapstruct.Mapping;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerResponseDto {
    private Long id;
    private String answer;
    private Long questionId;

}
