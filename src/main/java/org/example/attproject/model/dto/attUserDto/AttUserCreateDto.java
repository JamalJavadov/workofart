package org.example.attproject.model.dto.attUserDto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.PastOrPresent;
import lombok.*;
import org.example.attproject.model.entity.Department;
import org.example.attproject.model.entity.Role;
import org.example.attproject.model.entity.Status;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttUserCreateDto {

    private String userNameAtt;


    private String fullName;


    private String email;


    private String phoneNumber;


    @Enumerated(EnumType.STRING)
    private Department department;


    private String position;


    private String employeeId;



    @Enumerated(EnumType.STRING)
    private Role role;


//    private AttUser manager;


    @PastOrPresent(message = "Join date gələcək tarix ola bilməz")
    private LocalDate joinDate;


    @Enumerated(EnumType.STRING)
    private Status status;


    private String officeLocation;


    private String profilePictureUrl;

}
