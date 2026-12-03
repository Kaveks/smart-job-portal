
package com.kaveks.commonlib.dto.jobtag;

import jakarta.validation.constraints.NotNull;

public record JobTagActivationRequest(

        @NotNull
        Boolean active

) {
}
