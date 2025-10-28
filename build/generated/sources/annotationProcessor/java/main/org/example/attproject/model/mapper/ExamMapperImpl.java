package org.example.attproject.model.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.examDto.ExamCreateDto;
import org.example.attproject.model.dto.examDto.ExamResponseDto;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;
import org.example.attproject.model.dto.questionDto.QuestionResponseDto;
import org.example.attproject.model.entity.Exam;
import org.example.attproject.model.entity.Question;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-27T10:50:04+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.7 (Oracle Corporation)"
)
@Component
public class ExamMapperImpl implements ExamMapper {

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public Exam toEntity(ExamCreateDto examCreateDto) {
        if ( examCreateDto == null ) {
            return null;
        }

        Exam.ExamBuilder exam = Exam.builder();

        exam.name( examCreateDto.getName() );
        exam.description( examCreateDto.getDescription() );
        exam.questions( questionCreateDtoListToQuestionList( examCreateDto.getQuestions() ) );

        return exam.build();
    }

    @Override
    public ExamResponseDto toDto(Exam exam) {
        if ( exam == null ) {
            return null;
        }

        ExamResponseDto.ExamResponseDtoBuilder examResponseDto = ExamResponseDto.builder();

        if ( exam.getId() != null ) {
            examResponseDto.id( exam.getId() );
        }
        examResponseDto.name( exam.getName() );
        examResponseDto.description( exam.getDescription() );
        examResponseDto.questions( questionListToQuestionResponseDtoList( exam.getQuestions() ) );

        return examResponseDto.build();
    }

    protected List<Question> questionCreateDtoListToQuestionList(List<QuestionCreateDto> list) {
        if ( list == null ) {
            return null;
        }

        List<Question> list1 = new ArrayList<Question>( list.size() );
        for ( QuestionCreateDto questionCreateDto : list ) {
            list1.add( questionMapper.toEntity( questionCreateDto ) );
        }

        return list1;
    }

    protected List<QuestionResponseDto> questionListToQuestionResponseDtoList(List<Question> list) {
        if ( list == null ) {
            return null;
        }

        List<QuestionResponseDto> list1 = new ArrayList<QuestionResponseDto>( list.size() );
        for ( Question question : list ) {
            list1.add( questionMapper.toDto( question ) );
        }

        return list1;
    }
}
