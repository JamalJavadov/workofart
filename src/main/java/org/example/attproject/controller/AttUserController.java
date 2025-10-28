package org.example.attproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.service.AttUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class AttUserController {
    private final AttUserService attUserService;

    @PostMapping("/create")
    public ResponseEntity<AttUserResponseDto> create(@RequestBody AttUserCreateDto attUserCreateDto) {
        return ResponseEntity.ok(attUserService.createUser(attUserCreateDto));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/details")
    public ResponseEntity<AttUserResponseDto> getDetails(Authentication authentication) {
        return ResponseEntity.ok(attUserService.getUser(authentication.getName()));
    }
}
