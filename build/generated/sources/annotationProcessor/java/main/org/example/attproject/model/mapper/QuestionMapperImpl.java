package org.example.attproject.model.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.answerDto.AnswerCreateDto;
import org.example.attproject.model.dto.answerDto.AnswerResponseDto;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;
import org.example.attproject.model.dto.questionDto.QuestionResponseDto;
import org.example.attproject.model.entity.Answer;
import org.example.attproject.model.entity.Exam;
import org.example.attproject.model.entity.Question;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-27T10:50:05+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.7 (Oracle Corporation)"
)
@Component
public class QuestionMapperImpl implements QuestionMapper {

    @Autowired
    private AnswerMapper answerMapper;

    @Override
    public Question toEntity(QuestionCreateDto questionCreateDto) {
        if ( questionCreateDto == null ) {
            return null;
        }

        Question.QuestionBuilder question = Question.builder();

        question.question( questionCreateDto.getQuestion() );
        question.answers( answerCreateDtoListToAnswerList( questionCreateDto.getAnswers() ) );

        return question.build();
    }

    @Override
    public QuestionResponseDto toDto(Question question) {
        if ( question == null ) {
            return null;
        }

        QuestionResponseDto.QuestionResponseDtoBuilder questionResponseDto = QuestionResponseDto.builder();

        Long id = questionExamId( question );
        if ( id != null ) {
            questionResponseDto.examId( id );
        }
        if ( question.getId() != null ) {
            questionResponseDto.id( question.getId() );
        }
        questionResponseDto.question( question.getQuestion() );
        questionResponseDto.answers( answerListToAnswerResponseDtoList( question.getAnswers() ) );

        return questionResponseDto.build();
    }

    protected List<Answer> answerCreateDtoListToAnswerList(List<AnswerCreateDto> list) {
        if ( list == null ) {
            return null;
        }

        List<Answer> list1 = new ArrayList<Answer>( list.size() );
        for ( AnswerCreateDto answerCreateDto : list ) {
            list1.add( answerMapper.toEntity( answerCreateDto ) );
        }

        return list1;
    }

    private Long questionExamId(Question question) {
        Exam exam = question.getExam();
        if ( exam == null ) {
            return null;
        }
        return exam.getId();
    }

    protected List<AnswerResponseDto> answerListToAnswerResponseDtoList(List<Answer> list) {
        if ( list == null ) {
            return null;
        }

        List<AnswerResponseDto> list1 = new ArrayList<AnswerResponseDto>( list.size() );
        for ( Answer answer : list ) {
            list1.add( answerMapper.toDto( answer ) );
        }

        return list1;
    }
}
