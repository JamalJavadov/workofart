package org.example.attproject.model.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.example.attproject.model.dto.departmentDto.DepartmentResponseDto;
import org.example.attproject.model.dto.userFileDto.UserFileResponseDto;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.entity.UserFile;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-06T11:57:02+0400",
    comments = "version: 1.6.3, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.14.3.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class UserFileMapperImpl implements UserFileMapper {

    @Override
    public UserFileResponseDto toDto(UserFile userFile) {
        if ( userFile == null ) {
            return null;
        }

        UserFileResponseDto.UserFileResponseDtoBuilder userFileResponseDto = UserFileResponseDto.builder();

        userFileResponseDto.id( userFile.getId() );
        userFileResponseDto.originalName( userFile.getOriginalName() );
        userFileResponseDto.contentType( userFile.getContentType() );
        userFileResponseDto.sizeBytes( userFile.getSizeBytes() );
        userFileResponseDto.flagged( userFile.isFlagged() );
        userFileResponseDto.createdAt( userFile.getCreatedAt() );
        userFileResponseDto.departments( departmentListToDepartmentResponseDtoList( userFile.getDepartments() ) );
        userFileResponseDto.fileName( userFile.getFileName() );
        userFileResponseDto.description( userFile.getDescription() );

        userFileResponseDto.imageUrl( userFile.getImageStoredName() != null ? "/api/files/" + userFile.getId() + "/image" : null );

        return userFileResponseDto.build();
    }

    protected DepartmentResponseDto departmentToDepartmentResponseDto(Department department) {
        if ( department == null ) {
            return null;
        }

        DepartmentResponseDto.DepartmentResponseDtoBuilder departmentResponseDto = DepartmentResponseDto.builder();

        departmentResponseDto.id( department.getId() );
        departmentResponseDto.name( department.getName() );
        departmentResponseDto.parentDepartment( departmentToDepartmentResponseDto( department.getParentDepartment() ) );

        return departmentResponseDto.build();
    }

    protected List<DepartmentResponseDto> departmentListToDepartmentResponseDtoList(List<Department> list) {
        if ( list == null ) {
            return null;
        }

        List<DepartmentResponseDto> list1 = new ArrayList<DepartmentResponseDto>( list.size() );
        for ( Department department : list ) {
            list1.add( departmentToDepartmentResponseDto( department ) );
        }

        return list1;
    }
}
