package org.example.attproject.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.auth.AuthenticationRequestDto;
import org.example.attproject.model.dto.auth.AuthenticationResponseDto;
import org.example.attproject.service.AttUserService;
import org.example.attproject.service.LdapAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LdapAuthService ldapAuthService;

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponseDto> login( @RequestBody AuthenticationRequestDto request) {
        AuthenticationResponseDto response = ldapAuthService.login(request);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/test")
    public String test() {
        return "test";
    }


}
