package com.example.nisfrontend.client;

import com.example.nisfrontend.dto.response.PageResponse;
import com.example.nisfrontend.dto.response.RouterResponse;
import com.example.nisfrontend.dto.response.RouterTreeResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class BackendClient {

    private final RestClient restClient;

    public BackendClient(RestClient backendRestClient) {
        this.restClient = backendRestClient;
    }

    public PageResponse<SiteResponse> getSites(int page, int size, String status, String city) {
        return restClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/api/v1/sites")
                            .queryParam("page", page)
                            .queryParam("size", size);
                    if (status != null) {
                        uriBuilder.queryParam("status", status);
                    }
                    if (city != null) {
                        uriBuilder.queryParam("city", city);
                    }
                    return uriBuilder.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<PageResponse<SiteResponse>>() {});
    }

    public SiteResponse getSite(Long id) {
        return restClient.get()
                .uri("/api/v1/sites/{id}", id)
                .retrieve()
                .body(SiteResponse.class);
    }

    public List<RouterResponse> getRouters(Long siteId) {
        return restClient.get()
                .uri("/api/v1/sites/{id}/routers", siteId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<RouterResponse>>() {});
    }

    public RouterTreeResponse getRouterTree(Long routerId) {
        return restClient.get()
                .uri("/api/v1/routers/{id}/tree", routerId)
                .retrieve()
                .body(RouterTreeResponse.class);
    }

    public boolean checkCredentials(String username, String password) {
        try {
            restClient.get()
                    .uri("/api/v1/sites?size=1")
                    .headers(h -> h.setBasicAuth(username, password, StandardCharsets.UTF_8))
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.Unauthorized e) {
            return false;
        }
    }
}
