package com.example.nisfrontend.service;

import com.example.nisfrontend.client.BackendClient;
import com.example.nisfrontend.dto.response.RouterResponse;
import com.example.nisfrontend.dto.response.RouterTreeResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import com.example.nisfrontend.dto.view.SiteDashboard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private BackendClient backendClient;

    @InjectMocks
    private DashboardService dashboardService;

    private static SiteResponse site(long id) {
        return new SiteResponse(id, "SITE-" + id, "Site " + id, "Address", "Sofia", "BG",
                null, null, "ACTIVE", null, null);
    }

    private static RouterResponse router(long id, long siteId) {
        return new RouterResponse(id, siteId, "router-" + id, "Cisco", "ASR", "SN" + id,
                "10.0.0." + id, "1.0", "IN_SERVICE", null, null);
    }

    private static RouterTreeResponse tree(long id, long siteId) {
        return new RouterTreeResponse(id, siteId, "router-" + id, "Cisco", "ASR", "SN" + id,
                "10.0.0." + id, "1.0", "IN_SERVICE", null, null, List.of());
    }

    @Test
    void getDashboard_loadsSiteAndTreeOfEveryRouter() {
        SiteResponse site = site(1L);
        when(backendClient.getSite(1L)).thenReturn(site);
        when(backendClient.getRouters(1L)).thenReturn(List.of(router(10L, 1L), router(11L, 1L)));
        when(backendClient.getRouterTree(10L)).thenReturn(tree(10L, 1L));
        when(backendClient.getRouterTree(11L)).thenReturn(tree(11L, 1L));

        SiteDashboard dashboard = dashboardService.getDashboard(1L);

        assertThat(dashboard.site()).isSameAs(site);
        assertThat(dashboard.routers()).extracting(RouterTreeResponse::id).containsExactly(10L, 11L);
    }

    @Test
    void getDashboard_siteWithoutRouters_returnsEmptyEquipment() {
        when(backendClient.getSite(1L)).thenReturn(site(1L));
        when(backendClient.getRouters(1L)).thenReturn(List.of());

        SiteDashboard dashboard = dashboardService.getDashboard(1L);

        assertThat(dashboard.routers()).isEmpty();
        verify(backendClient, never()).getRouterTree(any());
    }

    @Test
    void getDashboard_unknownSite_propagatesNotFoundAndLoadsNothingElse() {
        when(backendClient.getSite(99L)).thenThrow(HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, new byte[0], null));

        assertThatThrownBy(() -> dashboardService.getDashboard(99L))
                .isInstanceOf(HttpClientErrorException.NotFound.class);
        verify(backendClient, never()).getRouters(any());
    }
}