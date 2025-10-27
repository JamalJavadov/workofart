    package org.example.attproject.model.entity;

    import jakarta.persistence.*;
    import lombok.*;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Entity
    @Table(name = "answers")
    public class Answer {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        private String answer;

        private Boolean isCorrect;

        @JoinColumn(name = "question_id")
        @ManyToOne()
        private Question question;
    }
