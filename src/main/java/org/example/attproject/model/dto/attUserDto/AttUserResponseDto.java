package org.example.attproject.model.dto.attUserDto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.entity.Role;
import org.example.attproject.model.entity.Status;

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


    @Enumerated(EnumType.STRING)
    private Department department;


    private String position;


    private String employeeId;


    private Set<Role> roles;


//    private AttUser manager;

    private LocalDate joinDate;


    @Enumerated(EnumType.STRING)
    private Status status;


    private String officeLocation;


    private String profilePictureUrl;

}
