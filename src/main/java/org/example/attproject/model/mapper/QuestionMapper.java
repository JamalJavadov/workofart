package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.questionDto.QuestionCreateDto;
import org.example.attproject.model.dto.questionDto.QuestionResponseDto;
import org.example.attproject.model.entity.Question;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring" , uses = {AnswerMapper.class})
public interface QuestionMapper {

    Question toEntity(QuestionCreateDto questionCreateDto);

    @Mapping(target = "examId",source = "exam.id")
    QuestionResponseDto toDto(Question question);

}
