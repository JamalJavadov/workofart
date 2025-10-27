package org.example.attproject.model.mapper;

import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.attUserDto.AttUserCreateDto;
import org.example.attproject.model.dto.attUserDto.AttUserResponseDto;
import org.example.attproject.model.entity.AttUser;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-27T09:06:32+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class AttUserMapperImpl implements AttUserMapper {

    @Override
    public AttUser toEntity(AttUserCreateDto attUserCreateDto) {
        if ( attUserCreateDto == null ) {
            return null;
        }

        AttUser.AttUserBuilder attUser = AttUser.builder();

        attUser.userNameAtt( attUserCreateDto.getUserNameAtt() );
        attUser.fullName( attUserCreateDto.getFullName() );
        attUser.email( attUserCreateDto.getEmail() );
        attUser.phoneNumber( attUserCreateDto.getPhoneNumber() );
        attUser.department( attUserCreateDto.getDepartment() );
        attUser.position( attUserCreateDto.getPosition() );
        attUser.employeeId( attUserCreateDto.getEmployeeId() );
        attUser.role( attUserCreateDto.getRole() );
        attUser.joinDate( attUserCreateDto.getJoinDate() );
        attUser.status( attUserCreateDto.getStatus() );
        attUser.officeLocation( attUserCreateDto.getOfficeLocation() );
        attUser.profilePictureUrl( attUserCreateDto.getProfilePictureUrl() );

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
        attUserResponseDto.role( attUser.getRole() );
        attUserResponseDto.joinDate( attUser.getJoinDate() );
        attUserResponseDto.status( attUser.getStatus() );
        attUserResponseDto.officeLocation( attUser.getOfficeLocation() );
        attUserResponseDto.profilePictureUrl( attUser.getProfilePictureUrl() );

        return attUserResponseDto.build();
    }
}
