package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.service.RoleLookupService;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring",uses = {RoleMapper.class})
public interface AttUserMapper {

    @Mapping(target = "roles",expression = "java(roleLookup.toEntitiesByIds(dto.getRoleIds()))")
    AttUser toEntity(AttUserCreateDto dto, @Context RoleLookupService roleLookup);

    AttUserResponseDto toDto(AttUser attUser);
}
