package com.example.nisfrontend.config;


import com.example.nisfrontend.security.BackendUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient backendRestClient(RestClient.Builder builder,
                                        @Value("${nis.backend.base-url}") String baseUrl) {
        return builder
                .baseUrl(baseUrl)
                .requestInterceptor((request, body, execution) -> {
                    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                    if (auth != null
                            && auth.getPrincipal() instanceof BackendUser user
                            && !request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION))
                    {
                        request.getHeaders().setBasicAuth(user.username(), user.password(), StandardCharsets.UTF_8);
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
