package org.example.attproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.roleDto.RoleCreateDto;
import org.example.attproject.model.dto.roleDto.RoleResponseDto;
import org.example.attproject.service.RoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/role")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;

    @PostMapping("/create")
    public ResponseEntity<RoleResponseDto> create(@RequestBody RoleCreateDto roleCreateDto){
        return ResponseEntity.ok(roleService.create(roleCreateDto));
    }

    @GetMapping("all-roles")
    public ResponseEntity<List<RoleResponseDto>> getAll(){
        return ResponseEntity.ok(roleService.getRoles());
    }


}
