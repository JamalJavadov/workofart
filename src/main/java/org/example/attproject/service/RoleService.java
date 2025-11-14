package org.example.attproject.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.attproject.exception.RoleNotFoundException;
import org.example.attproject.model.dto.roleDto.RoleCreateDto;
import org.example.attproject.model.dto.roleDto.RoleResponseDto;
import org.example.attproject.model.entity.Role;
import org.example.attproject.model.mapper.RoleMapper;
import org.example.attproject.repository.RoleRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    public RoleResponseDto create(RoleCreateDto roleCreateDto   ) {
        Role role = roleMapper.toEntity(roleCreateDto);
        return roleMapper.toDto(roleRepository.save(role));
    }

    public List<RoleResponseDto> getRoles() {
        return roleRepository.findAll().stream()
                .map(roleMapper::toDto)
                .toList();
    }

    @Transactional
    public void deleteRole(long id) {
        int deleted = roleRepository.deleteByIdReturningCount(id);
        if (deleted == 0) {
            throw new RoleNotFoundException("Rol tapılmadı");
        }
    }
}
