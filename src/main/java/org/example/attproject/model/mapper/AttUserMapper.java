package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AttUserMapper {

    AttUser toEntity(AttUserCreateDto attUserCreateDto);

    AttUserResponseDto toDto(AttUser attUser);
}
