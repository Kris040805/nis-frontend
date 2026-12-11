package com.example.nisfrontend.service;

import com.example.nisfrontend.client.BackendClient;
import com.example.nisfrontend.dto.response.RouterTreeResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import com.example.nisfrontend.dto.view.SiteDashboard;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardService {
    private final BackendClient backendClient;

    public DashboardService(BackendClient backendClient) {
        this.backendClient = backendClient;
    }

    public SiteDashboard getDashboard(long siteId) {
        SiteResponse site = backendClient.getSite(siteId);
        List<RouterTreeResponse> routers = backendClient.getRouters(siteId).stream()
                .map(router -> backendClient.getRouterTree(router.id()))
                .toList();
        return new SiteDashboard(site, routers);
    }
}
