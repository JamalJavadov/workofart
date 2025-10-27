package org.example.attproject.model.mapper;

import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.examResultDto.ExamResultCreateDto;
import org.example.attproject.model.dto.examResultDto.ExamResultResponseDto;
import org.example.attproject.model.entity.ExamResult;
import org.example.attproject.service.EntityLookUpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-27T09:06:32+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class ExamResultMapperImpl implements ExamResultMapper {

    @Autowired
    private AnswerMapper answerMapper;
    @Autowired
    private AttUserMapper attUserMapper;
    @Autowired
    private QuestionMapper questionMapper;
    @Autowired
    private ExamMapper examMapper;

    @Override
    public ExamResult toEntity(ExamResultCreateDto dto, EntityLookUpService lookup) {
        if ( dto == null ) {
            return null;
        }

        ExamResult.ExamResultBuilder examResult = ExamResult.builder();

        examResult.attUser( lookup.attUserGet(dto.getAttUserId()) );
        examResult.exam( lookup.examGet(dto.getExamId()) );
        examResult.question( lookup.questionGet(dto.getQuestionId()) );
        examResult.answer( lookup.answerGet(dto.getAnswerId()) );

        return examResult.build();
    }

    @Override
    public ExamResultResponseDto toDto(ExamResult examResult) {
        if ( examResult == null ) {
            return null;
        }

        ExamResultResponseDto.ExamResultResponseDtoBuilder examResultResponseDto = ExamResultResponseDto.builder();

        examResultResponseDto.attUser( attUserMapper.toDto( examResult.getAttUser() ) );
        examResultResponseDto.exam( examMapper.toDto( examResult.getExam() ) );
        examResultResponseDto.question( questionMapper.toDto( examResult.getQuestion() ) );
        examResultResponseDto.answer( answerMapper.toDto( examResult.getAnswer() ) );

        return examResultResponseDto.build();
    }
}
