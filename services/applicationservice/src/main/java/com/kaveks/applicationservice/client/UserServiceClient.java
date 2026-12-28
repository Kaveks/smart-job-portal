package com.kaveks.applicationservice.client;

import com.kaveks.commonlib.dto.user.UserResponse;
import com.kaveks.commonweb.exception.DownstreamServiceExceptionHandler;
import com.kaveks.commonweb.security.jwt.JwtRequestExtractor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import java.net.URI;

@Component
public class UserServiceClient {

    private final RestClient userServiceRestClient;
    private final DownstreamServiceExceptionHandler exceptionHandler;
    private final JwtRequestExtractor jwtRequestExtractor;

    public UserServiceClient(
            @Qualifier("userServiceRestClient") RestClient userServiceRestClient,
            DownstreamServiceExceptionHandler exceptionHandler, JwtRequestExtractor jwtRequestExtractor
    ) {
        this.userServiceRestClient = userServiceRestClient;
        this.exceptionHandler = exceptionHandler;
        this.jwtRequestExtractor = jwtRequestExtractor;
    }

    public UserResponse getUserById(Jwt jwt) {
        Long userId=jwtRequestExtractor.extractUserId(jwt);
        String accessToken = jwt.getTokenValue();

        try {
            return userServiceRestClient.get()
                    .uri("/api/v1/users/{id}", userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(UserResponse.class);

        } catch (HttpStatusCodeException exception) {
            exceptionHandler.handle(
                    exception,
                    "User Service",
                    HttpMethod.GET,
                    URI.create("/api/v1/users/" + userId)
            );
            throw exception;
        }
    }
}