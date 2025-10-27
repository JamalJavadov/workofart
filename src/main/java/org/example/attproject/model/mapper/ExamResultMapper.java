package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.examResultDto.ExamResultCreateDto;
import org.example.attproject.model.dto.examResultDto.ExamResultResponseDto;
import org.example.attproject.model.entity.ExamResult;
import org.example.attproject.service.EntityLookUpService;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {AnswerMapper.class, AttUserMapper.class, QuestionMapper.class, ExamMapper.class})
public interface ExamResultMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "attUser",  expression = "java(lookup.attUserGet(dto.getAttUserId()))")
    @Mapping(target = "exam",     expression = "java(lookup.examGet(dto.getExamId()))")
    @Mapping(target = "question", expression = "java(lookup.questionGet(dto.getQuestionId()))")
    @Mapping(target = "answer",   expression = "java(lookup.answerGet(dto.getAnswerId()))")
    ExamResult toEntity(ExamResultCreateDto dto , @Context EntityLookUpService lookup);



    ExamResultResponseDto toDto(ExamResult examResult);

}
