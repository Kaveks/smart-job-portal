package com.kaveks.jobservice.config.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class RestClientConfig {

    @Bean
    public RestClient companyServiceRestClient(
            RestClient.Builder builder,
            @Value("${app.services.company.base-url}") String companyServiceUrl
    ) {
        return builder.clone()
                .baseUrl(companyServiceUrl)
                .build();
    }
}