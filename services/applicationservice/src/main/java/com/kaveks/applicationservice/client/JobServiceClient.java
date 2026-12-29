package com.kaveks.applicationservice.client;

import com.kaveks.commonlib.dto.job.JobResponse;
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
public class JobServiceClient {

    private final RestClient jobServiceRestClient;
    private final DownstreamServiceExceptionHandler exceptionHandler;

    public JobServiceClient(
            @Qualifier("jobServiceRestClient") RestClient jobServiceRestClient,
            DownstreamServiceExceptionHandler exceptionHandler
    ) {
        this.jobServiceRestClient = jobServiceRestClient;
        this.exceptionHandler = exceptionHandler;
    }

    public JobResponse getJobById(Long jobId, Jwt jwt) {
        try {
            String accessToken=jwt.getTokenValue();
            return jobServiceRestClient.get()
                    .uri("/api/v1/jobs/{id}", jobId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(JobResponse.class);

        } catch (HttpStatusCodeException exception) {  exceptionHandler.handle(
                exception,
                "Job Service",
                HttpMethod.GET,
                URI.create("/api/v1/jobs/" + jobId)
        );
            throw exception;
        }
    }
}