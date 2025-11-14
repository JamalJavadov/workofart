package org.example.attproject.model.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationRequestDto {
    @NotBlank(message = "Parol tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "Parolda təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String password;

    @NotBlank(message = "İstifadəçi adı tələb olunur.")
    @Pattern(
            regexp = "^[^<>\\\"'`&/\\\\]+$",
            message = "İstifadəçi adında təhlükəli simvollar (məs. <, >, \", ', `, &, /, \\) ola bilməz."
    )
    private String username;
}
