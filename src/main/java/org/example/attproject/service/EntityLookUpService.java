package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.entity.Answer;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.entity.Exam;
import org.example.attproject.model.entity.Question;
import org.example.attproject.repository.AnswerRepository;
import org.example.attproject.repository.AttUserRepository;
import org.example.attproject.repository.ExamRepository;
import org.example.attproject.repository.QuestionRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EntityLookUpService {
    private final AnswerRepository answerRepository;
    private final ExamRepository examRepository;
    private final AttUserRepository attUserRepository;
    private final QuestionRepository questionRepository;

    public Answer answerGet(long id){return answerRepository.findById(id).orElseThrow();   }
    public Exam examGet(long id){return examRepository.findById(id).orElseThrow();}
    public AttUser attUserGet(long id){return attUserRepository.findById(id).orElseThrow();}
    public Question questionGet(long id){return questionRepository.findById(id).orElseThrow();}


}
