package org.example.attproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.attUserDto.AttUserMiniResponseDto;
import org.example.attproject.service.WorkerDetailsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/worker")
@RequiredArgsConstructor
public class WorkerDetailsController {
    private final WorkerDetailsService workerDetailsService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/get-workers")
    public ResponseEntity<List<AttUserMiniResponseDto>> getWorkerDetails(Authentication authentication) {
        return ResponseEntity.ok(workerDetailsService.getOwnWorkers(authentication.getName()));
    }
}
