package org.example.attproject.service;

import lombok.RequiredArgsConstructor;
import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.entity.Role;
import org.example.attproject.model.mapper.AttUserMapper;
import org.example.attproject.repository.AttUserRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AttUserService {

    private final AttUserMapper attUserMapper;
    private final AttUserRepository repository;
    private final RoleLookupService service;

    public AttUserResponseDto createUser(AttUserCreateDto createDto){
        AttUser attUser = attUserMapper.toEntity(createDto,service);
        return attUserMapper.toDto(repository.save(attUser));
    }

    public AttUserResponseDto getUser(String email){
        AttUser attUser = repository.findByEmail(email).orElseThrow();
        return attUserMapper.toDto(attUser);
    }




}
