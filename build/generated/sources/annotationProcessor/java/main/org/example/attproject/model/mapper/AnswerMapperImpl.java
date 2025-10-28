package org.example.attproject.model.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.answerDto.AnswerCreateDto;
import org.example.attproject.model.dto.answerDto.AnswerResponseDto;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;
import org.example.attproject.model.entity.Answer;
import org.example.attproject.model.entity.Question;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-27T10:50:05+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.7 (Oracle Corporation)"
)
@Component
public class AnswerMapperImpl implements AnswerMapper {

    @Override
    public Answer toEntity(AnswerCreateDto answerCreateDto) {
        if ( answerCreateDto == null ) {
            return null;
        }

        Answer.AnswerBuilder answer = Answer.builder();

        answer.answer( answerCreateDto.getAnswer() );
        answer.isCorrect( answerCreateDto.getIsCorrect() );
        answer.question( questionCreateDtoToQuestion( answerCreateDto.getQuestion() ) );

        return answer.build();
    }

    @Override
    public AnswerResponseDto toDto(Answer answer) {
        if ( answer == null ) {
            return null;
        }

        AnswerResponseDto.AnswerResponseDtoBuilder answerResponseDto = AnswerResponseDto.builder();

        answerResponseDto.questionId( answerQuestionId( answer ) );
        answerResponseDto.id( answer.getId() );
        answerResponseDto.answer( answer.getAnswer() );

        return answerResponseDto.build();
    }

    protected List<Answer> answerCreateDtoListToAnswerList(List<AnswerCreateDto> list) {
        if ( list == null ) {
            return null;
        }

        List<Answer> list1 = new ArrayList<Answer>( list.size() );
        for ( AnswerCreateDto answerCreateDto : list ) {
            list1.add( toEntity( answerCreateDto ) );
        }

        return list1;
    }

    protected Question questionCreateDtoToQuestion(QuestionCreateDto questionCreateDto) {
        if ( questionCreateDto == null ) {
            return null;
        }

        Question.QuestionBuilder question = Question.builder();

        question.question( questionCreateDto.getQuestion() );
        question.answers( answerCreateDtoListToAnswerList( questionCreateDto.getAnswers() ) );

        return question.build();
    }

    private Long answerQuestionId(Answer answer) {
        Question question = answer.getQuestion();
        if ( question == null ) {
            return null;
        }
        return question.getId();
    }
}
