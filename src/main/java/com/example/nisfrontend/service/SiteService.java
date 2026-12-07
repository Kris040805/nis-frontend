package com.example.nisfrontend.service;

import com.example.nisfrontend.client.BackendClient;
import com.example.nisfrontend.dto.response.PageResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import org.springframework.stereotype.Service;

@Service
public class SiteService {

    private final BackendClient backendClient;


    public SiteService(BackendClient backendClient) {
        this.backendClient = backendClient;
    }

    public PageResponse<SiteResponse> getSites(int page, int size, String status, String city) {
        return backendClient.getSites(Math.max(page, 0), size, blankToNull(status), blankToNull(city));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
