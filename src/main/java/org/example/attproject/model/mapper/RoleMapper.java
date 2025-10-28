package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.roleDto.RoleCreateDto;
import org.example.attproject.model.dto.roleDto.RoleResponseDto;
import org.example.attproject.model.entity.Role;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    Role toEntity(RoleCreateDto roleCreateDto);

    RoleResponseDto toDto(Role role);
}
