package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.exception.AnswerNotFoundException;
import org.example.attproject.model.entity.Answer;
import org.example.attproject.repository.AnswerRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnswerService {
    //-o-o-

    private final AnswerRepository answerRepository;

    public boolean isAnswerCorrect( long answerId) {
        Answer answer = answerRepository.findById(answerId).orElseThrow(() -> new AnswerNotFoundException("Answer not found"));
        return answer.getIsCorrect();
    }
}
