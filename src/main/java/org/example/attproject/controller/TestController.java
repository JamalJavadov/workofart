package org.example.attproject.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test")
public class TestController {

    @GetMapping("/role-user")
    @PreAuthorize("hasRole('USER')")
    public String test(Authentication authentication){
        return "user role";
    }

    @GetMapping("/role-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String testAdmin(Authentication authentication){
        return "admin role";
    }
}
