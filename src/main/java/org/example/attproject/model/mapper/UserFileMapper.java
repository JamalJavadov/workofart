package org.example.attproject.model.mapper;

import org.example.attproject.model.dto.userFileDto.UserFileResponseDto;
import org.example.attproject.model.entity.UserFile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserFileMapper {

    @Mapping(
            target = "imageUrl",
            expression = "java(userFile.getImageStoredName() != null ? \"/api/files/\" + userFile.getId() + \"/image\" : null)"
    )
    UserFileResponseDto toDto(UserFile userFile);

}
