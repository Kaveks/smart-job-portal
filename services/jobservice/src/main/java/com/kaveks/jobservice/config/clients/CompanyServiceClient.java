
package com.kaveks.jobservice.config.clients;

import com.kaveks.commonweb.exception.DownstreamServiceExceptionHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class CompanyServiceClient {

    private final RestClient companyServiceRestClient;
    private final DownstreamServiceExceptionHandler exceptionHandler;

    public void verifyCompanyOwnership(Long companyId, String accessToken) {
        String endpoint = "/api/v1/companies/" + companyId + "/ownership";

        try {
            companyServiceRestClient.get()
                    .uri("/api/v1/companies/{id}/ownership", companyId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpStatusCodeException exception) {
            exceptionHandler.handle(
                    exception,
                    "Company Service",
                    HttpMethod.GET,
                    URI.create(endpoint)
            );
            throw exception;
        }
    }

    public void verifyCompanyEligibility(Long companyId, String accessToken) {
        String endpoint = "/api/v1/companies/" + companyId + "/eligibility";

        try {
            companyServiceRestClient.get()
                    .uri("/api/v1/companies/{id}/eligibility", companyId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpStatusCodeException exception) {
            exceptionHandler.handle(
                    exception,
                    "Company Service",
                    HttpMethod.GET,
                    URI.create(endpoint)
            );
            throw exception;
        }
    }
}
