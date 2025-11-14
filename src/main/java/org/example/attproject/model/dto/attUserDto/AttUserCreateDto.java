package org.example.attproject.model.dto.attUserDto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttUserCreateDto {

    @NotBlank(message = "İstifadəçi adı tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "İstifadəçi adında təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String userNameAtt;

    @NotBlank(message = "Tam ad tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Tam ad təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String fullName;

    @NotBlank(message = "Email tələb olunur.")
    @Email(message = "Düzgün email formatı daxil edin.")
    private String email;

    @NotBlank(message = "Telefon nömrəsi tələb olunur.")
    @Pattern(
            regexp = "^[0-9+\\-() ]+$",
            message = "Telefon nömrəsi yalnız rəqəmlər və +, -, (, ) simvollarından ibarət ola bilər."
    )
    private String phoneNumber;

    @Positive(message = "Department ID müsbət olmalıdır.")
    private long departmentId;

    @NotBlank(message = "Vəzifə tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Vəzifə adında təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String position;

    @NotBlank(message = "İşçi ID-si tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "İşçi ID-sində təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String employeeId;

    @NotEmpty(message = "Ən azı bir rol ID-si daxil edilməlidir.")
    private List<Long> roleIds;

    @PastOrPresent(message = "Join date gələcək tarix ola bilməz.")
    private LocalDate joinDate;

    @NotBlank(message = "Status tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Statusda təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String status;

    @NotBlank(message = "Ofis yeri tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Ofis yerində təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String officeLocation;

    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Profil şəkilinin URL-ində təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String profilePictureUrl;
}
