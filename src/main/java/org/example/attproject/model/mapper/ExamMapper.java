package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.examDto.ExamCreateDto;
import org.example.attproject.model.dto.examDto.ExamResponseDto;
import org.example.attproject.model.entity.Exam;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {QuestionMapper.class})
public interface ExamMapper {

    Exam toEntity(ExamCreateDto examCreateDto);

    ExamResponseDto toDto(Exam exam);
}
