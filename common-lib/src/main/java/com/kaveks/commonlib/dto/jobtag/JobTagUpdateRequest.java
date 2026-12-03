
package com.kaveks.commonlib.dto.jobtag;

import jakarta.validation.constraints.Size;

public record JobTagUpdateRequest(

        @Size(max = 100)
        String name

) {
}
