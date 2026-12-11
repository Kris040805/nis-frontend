package com.example.nisfrontend.dto.view;

import com.example.nisfrontend.dto.response.RouterTreeResponse;
import com.example.nisfrontend.dto.response.SiteResponse;

import java.util.List;

public record SiteDashboard(SiteResponse site, List<RouterTreeResponse> routers) {
}
