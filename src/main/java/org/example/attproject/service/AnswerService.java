package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.entity.Answer;
import org.example.attproject.repository.AnswerRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnswerService {
    private final AnswerRepository answerRepository;

    public boolean checkAnswer(long answerid) {
        Answer answer = answerRepository.findById(answerid).orElseThrow(() -> new RuntimeException("Answer not found"));
        return answer.getIsCorrect();
    }
}
