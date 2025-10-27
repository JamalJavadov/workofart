package org.example.attproject.model.dto.examResultDto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResultCreateDto {

    private long attUserId;

    private long examId;

    private long questionId;

    private long answerId;

}
