package org.example.attproject.model.dto.attUserDto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttUserUpdateDto {
    private String userNameAtt;
    private String fullName;
    private String email;
    private String phoneNumber;
    private Long departmentId;
    private String position;
    private String employeeId;
    private List<Long> roleIds;
    private Long managerId;
    private String status;
    private String officeLocation;
}
