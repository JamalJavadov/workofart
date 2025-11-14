package org.example.attproject.model.dto.questionDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.example.attproject.model.dto.answerDto.AnswerCreateDto;

import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionCreateDto {
    @NotBlank(message = "Sual mətni tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Sualda təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String question;

    @NotEmpty(message = "Ən azı bir cavab daxil edilməlidir.")
    @Valid
    private List<AnswerCreateDto> answers;
}
