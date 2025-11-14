package org.example.attproject.model.dto.answerDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerCreateDto {
    @NotBlank(message = "Cavab tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Cavabda təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String answer;

    @NotNull(message = "Doğru/yanlış göstəricisi tələb olunur.")
    private Boolean isCorrect;

    @NotNull(message = "Sual məlumatı tələb olunur.")
    @Valid
    private QuestionCreateDto question;
}
