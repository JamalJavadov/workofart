package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.answerDto.AnswerCreateDto;
import org.example.attproject.model.dto.answerDto.AnswerResponseDto;
import org.example.attproject.model.entity.Answer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AnswerMapper  {
    Answer toEntity(AnswerCreateDto answerCreateDto) ;

    @Mapping(target = "questionId",source = "question.id")
    AnswerResponseDto toDto(Answer answer);
}
