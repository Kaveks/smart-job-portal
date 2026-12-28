
package com.kaveks.applicationservice.client;

import com.kaveks.commonlib.dto.resume.ResumeResponse;
import com.kaveks.commonweb.exception.DownstreamServiceExceptionHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import java.net.URI;

@Component
public class ResumeServiceClient {

    private final RestClient resumeServiceRestClient;
    private final DownstreamServiceExceptionHandler exceptionHandler;

    public ResumeServiceClient(
            @Qualifier("resumeServiceRestClient") RestClient resumeServiceRestClient,
            DownstreamServiceExceptionHandler exceptionHandler
    ) {
        this.resumeServiceRestClient = resumeServiceRestClient;
        this.exceptionHandler = exceptionHandler;
    }

    public ResumeResponse getResumeById(Long resumeId, Jwt jwt) {
        try {
            String accessToken = jwt.getTokenValue();

            return resumeServiceRestClient.get()
                    .uri("/api/v1/resumes/{resumeId}", resumeId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(ResumeResponse.class);

        } catch (HttpStatusCodeException exception) {
            exceptionHandler.handle(
                    exception,
                    "Resume Service",
                    HttpMethod.GET,
                    URI.create("/api/v1/resumes/" + resumeId)
            );

            throw exception;
        }
    }
}
