package com.example.nisfrontend.client;

import com.example.nisfrontend.dto.response.PageResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BackendClient {

    private final RestClient restClient;

    public BackendClient(RestClient backendRestClient) {
        this.restClient = backendRestClient;
    }

    public PageResponse<SiteResponse> getSites(int page, int size) {
        return restClient.get()
                .uri("/api/v1/sites?page={page}&size={size}", page, size)
                .retrieve()
                .body(new ParameterizedTypeReference<PageResponse<SiteResponse>>() {});
    }
}
