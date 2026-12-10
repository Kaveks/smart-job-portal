package com.kaveks.commonlib.dto.resume;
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
public class PersonalInfoResponse {

    private String firstName;

    private String lastName;

    private String headline;

    private String email;

    private String phone;

    private String city;

    private String country;

    private String linkedIn;

    private String github;

    private String portfolio;

    private String website;
}
