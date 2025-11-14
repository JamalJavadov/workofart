package org.example.attproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.attproject.service.AnswerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/answer")
public class AnswerController {
    private final AnswerService answerService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/check/{answerid}")
    public ResponseEntity<Boolean> check(@PathVariable long answerid){
        return ResponseEntity.ok(answerService.isAnswerCorrect(answerid));
    }
}
