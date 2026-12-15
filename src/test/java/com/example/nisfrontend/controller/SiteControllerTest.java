package com.example.nisfrontend.controller;

import com.example.nisfrontend.config.SecurityConfig;
import com.example.nisfrontend.dto.response.PageResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import com.example.nisfrontend.service.SiteService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(SiteController.class)
@Import(SecurityConfig.class)
class SiteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SiteService siteService;

    private static PageResponse<SiteResponse> pageWithOneSite() {
        SiteResponse site = new SiteResponse(1L, "SITE-SOF-001", "Sofia Data Center", "Kukush Street 1",
                "Sofia", "BG", null, null, "ACTIVE", null, null);
        return new PageResponse<>(List.of(site), 0, 10, 1, 1);
    }

    @Test
    void sites_withoutLogin_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/sites"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    @WithMockUser
    void sites_byDefault_asksForFirstPageWithoutFiltersAndRendersTable() throws Exception {
        when(siteService.getSites(0, 10, null, null)).thenReturn(pageWithOneSite());

        mockMvc.perform(get("/sites"))
                .andExpect(status().isOk())
                .andExpect(view().name("sites"))
                .andExpect(content().string(containsString("SITE-SOF-001")))
                .andExpect(content().string(containsString("Sofia Data Center")))
                .andExpect(content().string(containsString("/sites/1/dashboard")));
    }

    @Test
    @WithMockUser
    void sites_passesPageAndFiltersToService_andKeepsThemInTheModel() throws Exception {
        when(siteService.getSites(2, 10, "ACTIVE", "Sofia")).thenReturn(pageWithOneSite());

        mockMvc.perform(get("/sites").param("page", "2").param("status", "ACTIVE").param("city", "Sofia"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("status", "ACTIVE"))
                .andExpect(model().attribute("city", "Sofia"));

        verify(siteService).getSites(2, 10, "ACTIVE", "Sofia");
    }

    @Test
    @WithMockUser
    void sites_whenNothingFound_showsEmptyMessage() throws Exception {
        when(siteService.getSites(0, 10, null, null))
                .thenReturn(new PageResponse<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get("/sites"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No sites found.")));
    }

    @Test
    @WithMockUser
    void root_redirectsToSites() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/sites"));
    }
}