package org.example.attproject.model.dto.userFileDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UserFileUpdateDto {

    @NotEmpty
    private List<Long> departmentIds;

    @NotBlank
    @Size(max = 255)
    private String fileName;

    @Size(max = 1000)
    private String description;

    /**
     * Əgər mövcud şəkili silmək istəyirsənsə
     * və yeni image göndərmirsənsə → true göndər.
     * Göndərməsən və ya false olsa – şəkil qalır (yalnız yeni image gələrsə dəyişir).
     */
    private Boolean removeImage;
}
