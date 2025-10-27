package org.example.attproject.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.answerDto.AnswerCreateDto;
import org.example.attproject.model.dto.examDto.ExamCreateDto;
import org.example.attproject.model.dto.examDto.ExamResponseDto;
import org.example.attproject.model.dto.questionDto.QuestionCreateDto;
import org.example.attproject.model.entity.Answer;
import org.example.attproject.model.entity.Exam;
import org.example.attproject.model.entity.Question;
import org.example.attproject.model.mapper.ExamMapper;
import org.example.attproject.repository.ExamRepository;
import org.example.attproject.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamService {
    private final ExamRepository examRepository;
    private final ExamMapper examMapper;

    @Transactional
    public ExamResponseDto createExam(ExamCreateDto dto) {
        Exam exam = examMapper.toEntity(dto);
        List<Question> questions = exam.getQuestions().stream()
                .map(question -> {
                    question.setExam(exam);
                    question.getAnswers().stream()
                            .map(answer -> {
                                answer.setQuestion(question);
                                return answer;
                            })
                            .toList();
                    return question;
                })
                .toList();
//        questions =  questions.stream()
//                        .map(question -> {
//                            question.getAnswers().stream().map(
//                                    answer -> {
//                                        answer.setQuestion(question);
//                                        return answer;
//                                    }
//                            );
//                            return question;
//                        }).toList();

        exam.setQuestions(questions);

        return examMapper.toDto(examRepository.save(exam));
    }

    public List<ExamResponseDto> getExams(){
        return examRepository.findAll().stream()
                .map(examMapper::toDto)
                .toList();
    }


}
