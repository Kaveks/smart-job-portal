package com.kaveks.applicationservice.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ApplicationNoteRequest {

    @NotBlank(message = "Note content is required")
    @Size(max = 5000, message = "Note content cannot exceed 5000 characters")
    private String content;
}