
package com.kaveks.commonlib.dto.jobtag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobTagRequest(

        @NotBlank
        @Size(max = 100)
        String name

) {
}
