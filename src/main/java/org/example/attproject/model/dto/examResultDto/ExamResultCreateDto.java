package org.example.attproject.model.dto.examResultDto;

import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResultCreateDto {

    @Positive(message = "İstifadəçi ID-si müsbət olmalıdır.")
    private long attUserId;

    @Positive(message = "İmtahan ID-si müsbət olmalıdır.")
    private long examId;

    @Positive(message = "Sual ID-si müsbət olmalıdır.")
    private long questionId;

    @Positive(message = "Cavab ID-si müsbət olmalıdır.")
    private long answerId;

}
