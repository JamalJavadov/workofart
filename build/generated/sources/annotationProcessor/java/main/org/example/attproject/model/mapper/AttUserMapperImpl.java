package org.example.attproject.model.mapper;

import java.util.LinkedHashSet;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserMiniResponseDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.dto.attUserDto.AttUserUpdateDto;
import org.example.attproject.model.dto.roleDto.RoleResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.entity.Role;
import org.example.attproject.service.RoleLookupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-05T11:53:46+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class AttUserMapperImpl implements AttUserMapper {

    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private DepartmentMapper departmentMapper;
    @Autowired
    private RoleLookupService roleLookupService;

    @Override
    public AttUser toEntity(AttUserCreateDto dto) {
        if ( dto == null ) {
            return null;
        }

        AttUser.AttUserBuilder attUser = AttUser.builder();

        attUser.roles( roleLookupService.toEntitiesByIds( dto.getRoleIds() ) );
        attUser.department( roleLookupService.getDepartment( dto.getDepartmentId() ) );
        attUser.userNameAtt( dto.getUserNameAtt() );
        attUser.fullName( dto.getFullName() );
        attUser.email( dto.getEmail() );
        attUser.phoneNumber( dto.getPhoneNumber() );
        attUser.position( dto.getPosition() );
        attUser.employeeId( dto.getEmployeeId() );
        attUser.joinDate( dto.getJoinDate() );
        attUser.status( dto.getStatus() );
        attUser.officeLocation( dto.getOfficeLocation() );
        attUser.profilePictureUrl( dto.getProfilePictureUrl() );

        return attUser.build();
    }

    @Override
    public AttUserResponseDto toDto(AttUser attUser) {
        if ( attUser == null ) {
            return null;
        }

        AttUserResponseDto.AttUserResponseDtoBuilder attUserResponseDto = AttUserResponseDto.builder();

        attUserResponseDto.id( attUser.getId() );
        attUserResponseDto.userNameAtt( attUser.getUserNameAtt() );
        attUserResponseDto.fullName( attUser.getFullName() );
        attUserResponseDto.email( attUser.getEmail() );
        attUserResponseDto.phoneNumber( attUser.getPhoneNumber() );
        attUserResponseDto.department( departmentMapper.toDto( attUser.getDepartment() ) );
        attUserResponseDto.position( attUser.getPosition() );
        attUserResponseDto.employeeId( attUser.getEmployeeId() );
        attUserResponseDto.roles( roleSetToRoleResponseDtoSet( attUser.getRoles() ) );
        attUserResponseDto.joinDate( attUser.getJoinDate() );
        attUserResponseDto.status( attUser.getStatus() );
        attUserResponseDto.officeLocation( attUser.getOfficeLocation() );
        attUserResponseDto.profilePictureUrl( attUser.getProfilePictureUrl() );

        return attUserResponseDto.build();
    }

    @Override
    public AttUserMiniResponseDto toMiniDto(AttUser attUser) {
        if ( attUser == null ) {
            return null;
        }

        AttUserMiniResponseDto.AttUserMiniResponseDtoBuilder attUserMiniResponseDto = AttUserMiniResponseDto.builder();

        attUserMiniResponseDto.id( attUser.getId() );
        attUserMiniResponseDto.userNameAtt( attUser.getUserNameAtt() );

        return attUserMiniResponseDto.build();
    }

    @Override
    public AttUser updateEntityFromDto(AttUserUpdateDto dto, RoleLookupService roleLookup, AttUser entity) {
        if ( dto == null ) {
            return entity;
        }

        if ( entity.getRoles() != null ) {
            Set<Role> set = roleLookupService.toEntitiesByIds( dto.getRoleIds() );
            if ( set != null ) {
                entity.getRoles().clear();
                entity.getRoles().addAll( set );
            }
        }
        else {
            Set<Role> set = roleLookupService.toEntitiesByIds( dto.getRoleIds() );
            if ( set != null ) {
                entity.setRoles( set );
            }
        }
        if ( dto.getDepartmentId() != null ) {
            entity.setDepartment( roleLookupService.getDepartment( dto.getDepartmentId() ) );
        }
        if ( dto.getManagerId() != null ) {
            entity.setManager( roleLookupService.getUser( dto.getManagerId() ) );
        }
        if ( dto.getUserNameAtt() != null ) {
            entity.setUserNameAtt( dto.getUserNameAtt() );
        }
        if ( dto.getFullName() != null ) {
            entity.setFullName( dto.getFullName() );
        }
        if ( dto.getEmail() != null ) {
            entity.setEmail( dto.getEmail() );
        }
        if ( dto.getPhoneNumber() != null ) {
            entity.setPhoneNumber( dto.getPhoneNumber() );
        }
        if ( dto.getPosition() != null ) {
            entity.setPosition( dto.getPosition() );
        }
        if ( dto.getEmployeeId() != null ) {
            entity.setEmployeeId( dto.getEmployeeId() );
        }
        if ( dto.getStatus() != null ) {
            entity.setStatus( dto.getStatus() );
        }
        if ( dto.getOfficeLocation() != null ) {
            entity.setOfficeLocation( dto.getOfficeLocation() );
        }

        return entity;
    }

    protected Set<RoleResponseDto> roleSetToRoleResponseDtoSet(Set<Role> set) {
        if ( set == null ) {
            return null;
        }

        Set<RoleResponseDto> set1 = LinkedHashSet.newLinkedHashSet( set.size() );
        for ( Role role : set ) {
            set1.add( roleMapper.toDto( role ) );
        }

        return set1;
    }
}
