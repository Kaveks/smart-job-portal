package com.kaveks.applicationservice.payload;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationWithdraw {
    private String reason;
}