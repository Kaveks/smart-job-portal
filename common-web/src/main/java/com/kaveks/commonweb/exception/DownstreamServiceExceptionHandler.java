
package com.kaveks.commonweb.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;

@Component
public class DownstreamServiceExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(DownstreamServiceExceptionHandler.class);

    private final ObjectMapper objectMapper;

    public DownstreamServiceExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void handle(
            HttpStatusCodeException exception,
            String serviceName,
            HttpMethod method,
            URI uri
    ) {
        HttpStatusCode status = exception.getStatusCode();

        String detail = exception.getStatusText();

        String responseBody = exception.getResponseBodyAsString();

        if (!responseBody.isBlank()) {
            try {
                JsonNode response = objectMapper.readTree(responseBody);

                if (response.hasNonNull("detail")) {
                    detail = response.get("detail").asString();
                } else if (response.hasNonNull("title")) {
                    detail = response.get("title").asString();
                } else if (response.hasNonNull("message")) {
                    detail = response.get("message").asString();
                }

            } catch (Exception ignored) {
                // Use the HTTP status text when the response is not valid JSON.
            }
        }

        String message = String.format(
                "The request could not be completed because %s returned HTTP %s " +
                        "while processing %s %s. Reason: %s.",
                serviceName,
                status.value(),
                method,
                uri,
                detail
        );

        // Log the original exception and stack trace for debugging.
        log.error(
                "Downstream API request failed. Service: {}, Method: {}, URI: {}, Status: {}",
                serviceName,
                method,
                uri,
                status.value(),
                exception
        );

        throw new ResponseStatusException(status, message, exception);
    }
}
