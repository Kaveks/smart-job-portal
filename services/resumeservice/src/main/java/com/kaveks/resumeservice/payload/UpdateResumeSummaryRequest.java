
package com.kaveks.resumeservice.payload;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateResumeSummaryRequest {

    @Size(max = 5000, message = "Summary cannot exceed 5000 characters")
    private String summary;
}
