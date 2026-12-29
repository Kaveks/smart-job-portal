
package com.kaveks.applicationservice.config.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class RestClientConfig {

    @Bean
    public RestClient jobServiceRestClient(
            RestClient.Builder builder,
            @Value("${app.services.job.base-url}") String jobServiceUrl
    ) {
        return builder.clone()
                .baseUrl(jobServiceUrl)
                .build();
    }

    @Bean
    public RestClient companyServiceRestClient(
            RestClient.Builder builder,
            @Value("${app.services.company.base-url}") String companyServiceUrl
    ) {
        return builder.clone()
                .baseUrl(companyServiceUrl)
                .build();
    }

    @Bean
    public RestClient userServiceRestClient(
            RestClient.Builder builder,
            @Value("${app.services.user.base-url}") String userServiceUrl
    ) {
        return builder.clone()
                .baseUrl(userServiceUrl)
                .build();
    }

    @Bean
    public RestClient resumeServiceRestClient(
            RestClient.Builder builder,
            @Value("${app.services.resume.base-url}") String resumeServiceUrl
    ) {
        return builder.clone()
                .baseUrl(resumeServiceUrl)
                .build();
    }
}
