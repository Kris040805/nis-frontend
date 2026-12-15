package com.example.nisfrontend.service;

import com.example.nisfrontend.client.BackendClient;
import com.example.nisfrontend.dto.response.PageResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SiteServiceTest {

    @Mock
    private BackendClient backendClient;

    @InjectMocks
    private SiteService siteService;

    private final PageResponse<SiteResponse> page = new PageResponse<>(List.of(), 0,10,0,0);

    @Test
    void getSites_passesPagingAndFiltersToBackend() {
        when(backendClient.getSites(2, 10, "ACTIVE", "Sofia")).thenReturn(page);

        assertThat(siteService.getSites(2, 10, "ACTIVE", "Sofia")).isSameAs(page);
    }

    @Test
    void getSites_blankFiltersAreNotSent() {
        when(backendClient.getSites(0, 10, null, null)).thenReturn(page);

        assertThat(siteService.getSites(0, 10, "", "   ")).isSameAs(page);
    }

    @Test
    void getSites_trimsFilterValues() {
        when(backendClient.getSites(0, 10, "ACTIVE", "Sofia")).thenReturn(page);

        assertThat(siteService.getSites(0, 10, " ACTIVE ", "  Sofia ")).isSameAs(page);
    }

    @Test
    void getSites_negativePageFallsBackToFirstPage() {
        when(backendClient.getSites(0, 10, null, null)).thenReturn(page);

        assertThat(siteService.getSites(-5, 10, null, null)).isSameAs(page);
    }

}
