
package com.kaveks.commonlib.dto.resume;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalInfoUpdate {

    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @Size(max = 200)
    private String headline;

    @Email(message = "Please provide a valid email address")
    @Size(max = 150)
    private String email;

    @Size(max = 30)
    private String phone;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String country;

    @Size(max = 500)
    private String linkedIn;

    @Size(max = 500)
    private String github;

    @Size(max = 500)
    private String portfolio;

    @Size(max = 500)
    private String website;
}
