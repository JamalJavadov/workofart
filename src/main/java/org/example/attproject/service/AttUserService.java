package org.example.attproject.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.attproject.exception.UserNotFoundException;
import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.dto.attUserDto.AttUserUpdateDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.mapper.AttUserMapper;
import org.example.attproject.repository.AttUserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttUserService {

    private final AttUserMapper attUserMapper;
    private final AttUserRepository repository;
    private final RoleLookupService roleLookupService;

    public AttUserResponseDto createUser(AttUserCreateDto createDto){
        AttUser attUser = attUserMapper.toEntity(createDto);
        return attUserMapper.toDto(repository.save(attUser));
    }

    public AttUserResponseDto getUser(String email){
        AttUser attUser = repository.findByEmail(email).orElseThrow();
        return attUserMapper.toDto(attUser);
    }


    @Transactional
    public void deleteByIdStrict(long id){
        int deleted = repository.deleteByIdReturningCount(id);
        if(deleted == 0){
            throw new UserNotFoundException("User tapılmadı");
        }
    }

    public AttUserResponseDto getUserByEmail(String email){
        AttUser attUser = repository.findByEmail(email).orElseThrow();
        return attUserMapper.toDto(attUser);
    }

    public AttUserResponseDto getUserById(long id){
        AttUser attUser = repository.findById(id).orElseThrow();
        return attUserMapper.toDto(attUser);
    }

    public List<AttUserResponseDto> getAllUsers(){
        return repository.findAll().stream()
                .map(attUserMapper::toDto)
                .toList();
    }

    public AttUserResponseDto updateUser(AttUserUpdateDto dto, long id){
        AttUser attUser = repository.findById(id).orElseThrow(()-> new UserNotFoundException("User not found"));
        attUser = attUserMapper.updateEntityFromDto(dto, roleLookupService,attUser);
        return attUserMapper.toDto(repository.save(attUser));
    }
}
