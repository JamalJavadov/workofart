package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;
import org.example.attproject.model.dto.questionDto.QuestionResponseDto;
import org.example.attproject.repository.QuestionRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionRepository questionRepository;

//    public QuestionResponseDto createQuestion(QuestionCreateDto questionCreateDto) {
//
//
//    }
}
