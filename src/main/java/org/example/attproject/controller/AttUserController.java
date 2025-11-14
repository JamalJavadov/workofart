package org.example.attproject.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.dto.attUserDto.AttUserUpdateDto;
import org.example.attproject.service.AttUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class AttUserController {
    private final AttUserService attUserService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<AttUserResponseDto> create(@RequestBody AttUserCreateDto attUserCreateDto) {
        return ResponseEntity.ok(attUserService.createUser(attUserCreateDto));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/details")
    public ResponseEntity<AttUserResponseDto> getDetails(Authentication authentication) {
        return ResponseEntity.ok(attUserService.getUser(authentication.getName()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable @Positive long id) {
        attUserService.deleteByIdStrict(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get/{id}")
    public ResponseEntity<AttUserResponseDto> getById(@PathVariable @Positive long id) {
        return ResponseEntity.ok(attUserService.getUserById(id));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-all")
    public ResponseEntity<List<AttUserResponseDto>> getAll() {
        return ResponseEntity.ok(attUserService.getAllUsers());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update/{id}")
    public ResponseEntity<AttUserResponseDto> getAll(@PathVariable @Positive long id,@RequestBody AttUserUpdateDto attUserUpdateDto) {
        return ResponseEntity.ok(attUserService.updateUser(attUserUpdateDto,id));
    }
}
