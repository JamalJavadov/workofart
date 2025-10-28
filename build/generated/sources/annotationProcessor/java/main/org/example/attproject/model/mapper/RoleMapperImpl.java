package org.example.attproject.model.mapper;

import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.roleDto.RoleCreateDto;
import org.example.attproject.model.dto.roleDto.RoleResponseDto;
import org.example.attproject.model.entity.Role;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-28T09:18:01+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class RoleMapperImpl implements RoleMapper {

    @Override
    public Role toEntity(RoleCreateDto roleCreateDto) {
        if ( roleCreateDto == null ) {
            return null;
        }

        Role.RoleBuilder role = Role.builder();

        role.role( roleCreateDto.getRole() );

        return role.build();
    }

    @Override
    public RoleResponseDto toDto(Role role) {
        if ( role == null ) {
            return null;
        }

        RoleResponseDto.RoleResponseDtoBuilder roleResponseDto = RoleResponseDto.builder();

        if ( role.getId() != null ) {
            roleResponseDto.id( role.getId() );
        }
        roleResponseDto.role( role.getRole() );

        return roleResponseDto.build();
    }
}
