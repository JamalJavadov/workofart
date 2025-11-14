package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.roleDto.RoleCreateDto;
import org.example.attproject.model.dto.roleDto.RoleResponseDto;
import org.example.attproject.model.entity.Role;
import org.example.attproject.service.RoleReferenceResolver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = RoleReferenceResolver.class)
public interface RoleMapper {

    @Mapping(target = "parentRole", source = "parentRoleId", qualifiedByName = "roleByIdOrNull")
    Role toEntity(RoleCreateDto roleCreateDto);

    RoleResponseDto toDto(Role role);
}
