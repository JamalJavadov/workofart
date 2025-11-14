package org.example.attproject.model.mapper;

import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.roleDto.RoleCreateDto;
import org.example.attproject.model.dto.roleDto.RoleResponseDto;
import org.example.attproject.model.entity.Role;
import org.example.attproject.service.RoleReferenceResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-04T17:42:58+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class RoleMapperImpl implements RoleMapper {

    @Autowired
    private RoleReferenceResolver roleReferenceResolver;

    @Override
    public Role toEntity(RoleCreateDto roleCreateDto) {
        if ( roleCreateDto == null ) {
            return null;
        }

        Role.RoleBuilder role = Role.builder();

        role.parentRole( roleReferenceResolver.roleByIdOrNull( roleCreateDto.getParentRoleId() ) );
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
        roleResponseDto.parentRole( toDto( role.getParentRole() ) );

        return roleResponseDto.build();
    }
}
