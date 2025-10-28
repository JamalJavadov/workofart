package org.example.attproject.model.mapper;

import java.util.LinkedHashSet;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.example.attproject.model.entity.Role;
import org.example.attproject.service.RoleLookupService;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-28T09:18:01+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class AttUserMapperImpl implements AttUserMapper {

    @Override
    public AttUser toEntity(AttUserCreateDto dto, RoleLookupService roleLookup) {
        if ( dto == null ) {
            return null;
        }

        AttUser.AttUserBuilder attUser = AttUser.builder();

        attUser.userNameAtt( dto.getUserNameAtt() );
        attUser.fullName( dto.getFullName() );
        attUser.email( dto.getEmail() );
        attUser.phoneNumber( dto.getPhoneNumber() );
        attUser.department( dto.getDepartment() );
        attUser.position( dto.getPosition() );
        attUser.employeeId( dto.getEmployeeId() );
        attUser.joinDate( dto.getJoinDate() );
        attUser.status( dto.getStatus() );
        attUser.officeLocation( dto.getOfficeLocation() );
        attUser.profilePictureUrl( dto.getProfilePictureUrl() );

        attUser.roles( roleLookup.toEntitiesByIds(dto.getRoleIds()) );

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
        attUserResponseDto.department( attUser.getDepartment() );
        attUserResponseDto.position( attUser.getPosition() );
        attUserResponseDto.employeeId( attUser.getEmployeeId() );
        Set<Role> set = attUser.getRoles();
        if ( set != null ) {
            attUserResponseDto.roles( new LinkedHashSet<Role>( set ) );
        }
        attUserResponseDto.joinDate( attUser.getJoinDate() );
        attUserResponseDto.status( attUser.getStatus() );
        attUserResponseDto.officeLocation( attUser.getOfficeLocation() );
        attUserResponseDto.profilePictureUrl( attUser.getProfilePictureUrl() );

        return attUserResponseDto.build();
    }
}
