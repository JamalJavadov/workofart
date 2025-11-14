package org.example.attproject.model.dto.attUserDto;

import lombok.*;
import org.example.attproject.model.dto.departmentDto.DepartmentResponseDto;
import org.example.attproject.model.dto.roleDto.RoleResponseDto;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttUserResponseDto {

    private Long id;

    private String userNameAtt;


    private String fullName;


    private String email;


    private String phoneNumber;



    private DepartmentResponseDto department;


    private String position;


    private String employeeId;


    private Set<RoleResponseDto> roles;


//    private AttUser manager;

    private LocalDate joinDate;



    private String status;


    private String officeLocation;


    private String profilePictureUrl;

}
