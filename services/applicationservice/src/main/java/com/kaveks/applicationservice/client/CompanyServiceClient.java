package com.kaveks.applicationservice.client;

import com.kaveks.commonlib.dto.company.CompanyResponse;
import com.kaveks.commonweb.exception.DownstreamServiceExceptionHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;

@Component
public class CompanyServiceClient {

    private static final String MY_COMPANIES_ENDPOINT =
            "/api/v1/companies/my";

    private final RestClient companyServiceRestClient;
    private final DownstreamServiceExceptionHandler exceptionHandler;

    public CompanyServiceClient(
            @Qualifier("companyServiceRestClient")
            RestClient companyServiceRestClient,
            DownstreamServiceExceptionHandler exceptionHandler
    ) {
        this.companyServiceRestClient = companyServiceRestClient;
        this.exceptionHandler = exceptionHandler;
    }

    public List<CompanyResponse> getMyCompanies(Jwt jwt) {
        try {
            String accessToken = jwt.getTokenValue();

            List<CompanyResponse> companies =
                    companyServiceRestClient.get()
                            .uri(MY_COMPANIES_ENDPOINT)
                            .header(
                                    HttpHeaders.AUTHORIZATION,
                                    "Bearer " + accessToken
                            )
                            .retrieve()
                            .body(
                                    new ParameterizedTypeReference<
                                            List<CompanyResponse>
                                            >() {}
                            );

            return companies != null ? companies : List.of();

        } catch (HttpStatusCodeException exception) {
            exceptionHandler.handle(
                    exception,
                    "Company Service",
                    HttpMethod.GET,
                    URI.create(MY_COMPANIES_ENDPOINT)
            );
            throw exception;
        }
    }

    public CompanyResponse getCompanyById(Long companyId, Jwt jwt) {
        try {
            String accessToken = jwt.getTokenValue();

            return companyServiceRestClient.get()
                    .uri("/api/v1/companies/{id}", companyId)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + accessToken
                    )
                    .retrieve()
                    .body(CompanyResponse.class);

        } catch (HttpStatusCodeException exception) {
            exceptionHandler.handle(
                    exception,
                    "Company Service",
                    HttpMethod.GET,
                    URI.create("/api/v1/companies/" + companyId)
            );
            throw exception;
        }
    }
}