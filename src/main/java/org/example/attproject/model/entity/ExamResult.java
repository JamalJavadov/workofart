package org.example.attproject.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "exam_result")
public class ExamResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private AttUser attUser;

    @ManyToOne
    private Exam exam;

    @ManyToOne
    private Question question;

    @ManyToOne
    private Answer answer;


}
