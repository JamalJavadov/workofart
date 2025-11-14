package org.example.attproject.repository;

import org.example.attproject.model.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    boolean existsByIdAndIsCorrectTrue(long id);
}
