
package com.kaveks.commonlib.dto.jobtag;

import java.time.LocalDateTime;

public record JobTagResponse(

        Long id,
        String name,
        String slug,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
