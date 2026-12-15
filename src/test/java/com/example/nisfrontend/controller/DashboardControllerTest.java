package com.example.nisfrontend.controller;

import com.example.nisfrontend.config.SecurityConfig;
import com.example.nisfrontend.dto.response.CardResponse;
import com.example.nisfrontend.dto.response.RouterTreeResponse;
import com.example.nisfrontend.dto.response.ShelfTreeResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import com.example.nisfrontend.dto.response.SlotTreeResponse;
import com.example.nisfrontend.dto.view.SiteDashboard;
import com.example.nisfrontend.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(DashboardController.class)
@Import(SecurityConfig.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    private static SiteResponse site() {
        return new SiteResponse(1L, "SITE-SOF-001", "Sofia Data Center", "Kukush Street 1",
                "Sofia", "BG", null, null, "ACTIVE", null, null);
    }

    private static RouterTreeResponse router(List<ShelfTreeResponse> shelves) {
        return new RouterTreeResponse(1L, 1L, "router-sof-01", "Cisco", "ASR 9001", "SN-1",
                "10.10.1.1", "IOS XR 7.5", "IN_SERVICE", null, null, shelves);
    }

    @Test
    void dashboard_withoutLogin_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/sites/1/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    @WithMockUser
    void dashboard_showsSiteAndEquipmentHierarchy() throws Exception {
        CardResponse card = new CardResponse(1L, 1L, "PN-LINE-001", "CARD-SN-1", "LINE_CARD",
                24, "REV-A", "INSTALLED", null, null);
        SlotTreeResponse occupied = new SlotTreeResponse(1L, 1L, 1, "LINE", "OCCUPIED", null, null, card);
        SlotTreeResponse empty = new SlotTreeResponse(2L, 1L, 2, "LINE", "EMPTY", null, null, null);
        ShelfTreeResponse shelf = new ShelfTreeResponse(1L, 1L, 1, "CHASSIS", "SHELF-1", 2,
                "ACTIVE", null, null, List.of(occupied, empty));
        when(dashboardService.getDashboard(1L))
                .thenReturn(new SiteDashboard(site(), List.of(router(List.of(shelf)))));

        mockMvc.perform(get("/sites/1/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(content().string(containsString("Sofia Data Center")))
                .andExpect(content().string(containsString("router-sof-01")))
                .andExpect(content().string(containsString("CHASSIS")))
                .andExpect(content().string(containsString("PN PN-LINE-001")))
                .andExpect(content().string(containsString("No card")));

        verify(dashboardService).getDashboard(1L);
    }

    @Test
    @WithMockUser
    void dashboard_siteWithoutRouters_showsEmptyMessage() throws Exception {
        when(dashboardService.getDashboard(1L)).thenReturn(new SiteDashboard(site(), List.of()));

        mockMvc.perform(get("/sites/1/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No routers at this site.")));
    }

    @Test
    @WithMockUser
    void dashboard_routerWithoutShelves_showsEmptyMessage() throws Exception {
        when(dashboardService.getDashboard(1L))
                .thenReturn(new SiteDashboard(site(), List.of(router(List.of()))));

        mockMvc.perform(get("/sites/1/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No shelves.")));
    }
}