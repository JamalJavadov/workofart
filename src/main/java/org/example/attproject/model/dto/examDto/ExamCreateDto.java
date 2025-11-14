package org.example.attproject.model.dto.examDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamCreateDto {
    @NotBlank(message = "İmtahanın adı tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "İmtahan adında təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String name;

    @NotBlank(message = "İmtahanın təsviri tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Təsvir sahəsində təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String description;

    @NotEmpty(message = "Ən azı bir sual daxil edilməlidir.")
    @Valid
    private List<QuestionCreateDto> questions;
}
