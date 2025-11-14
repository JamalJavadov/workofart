package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.examResultDto.ExamResultCreateDto;
import org.example.attproject.model.dto.examResultDto.ExamResultResponseDto;
import org.example.attproject.model.entity.ExamResult;
import org.example.attproject.model.mapper.ExamResultMapper;
import org.example.attproject.repository.ExamResultRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ExamResultService {

    private final ExamResultMapper examResultMapper;
    private final ExamResultRepository examResultRepository;
    private final EntityLookUpService entityLookUpService;
    public ExamResultResponseDto createExamResult(ExamResultCreateDto examResultCreateDto){
        ExamResult examResult = examResultMapper.toEntity(examResultCreateDto,entityLookUpService);
        return examResultMapper.toDto(examResultRepository.save(examResult));
    }

    public List<ExamResultResponseDto> getUserExamResultsById(Long attUserId, Long examId){
        return examResultRepository.findAll().stream()
                .filter(examResult ->
                    Objects.equals(examResult.getAttUser().getId(), attUserId) &&
                            Objects.equals(examResult.getExam().getId(), examId)

                )
                .map(examResultMapper::toDto)
                .toList();
    }
}
