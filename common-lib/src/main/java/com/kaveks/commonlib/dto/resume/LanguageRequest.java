package com.kaveks.commonlib.dto.resume;

import com.kaveks.commonlib.domain.resume.LanguageProficiency;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LanguageRequest {

    @NotBlank(message = "Language name is required")
    @Size(max = 100, message = "Language name must not exceed 100 characters")
    private String name;

    @NotNull(message = "Language proficiency is required")
    private LanguageProficiency proficiency;

    @Min(value = 0, message = "Display order cannot be negative")
    @Max(value = 1000, message = "Display order cannot exceed 1000")
    private Integer displayOrder = 0;
}