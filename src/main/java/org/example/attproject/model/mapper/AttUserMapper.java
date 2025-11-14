package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserMiniResponseDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.dto.attUserDto.AttUserUpdateDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.service.RoleLookupService;
import org.mapstruct.*;

@Mapper(componentModel = "spring",uses = {RoleMapper.class,DepartmentMapper.class,RoleLookupService.class}, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AttUserMapper {

    @Mapping(target = "roles",source = "roleIds",qualifiedByName = "toEntitiesByIds")
    @Mapping(target = "department",source = "departmentId",qualifiedByName = "getDepartment")
    AttUser toEntity(AttUserCreateDto dto);

    AttUserResponseDto toDto(AttUser attUser);

    AttUserMiniResponseDto toMiniDto(AttUser attUser);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
    @Mappings({
            @Mapping(target = "roles",source = "roleIds",qualifiedByName = "toEntitiesByIds"),
            @Mapping(target = "department",source = "departmentId",qualifiedByName = "getDepartment"),
            @Mapping(target = "manager", source = "managerId",qualifiedByName = "getUser")
    })
    AttUser updateEntityFromDto(AttUserUpdateDto dto,
                                           @Context RoleLookupService roleLookup,
                                           @MappingTarget AttUser entity);
}
