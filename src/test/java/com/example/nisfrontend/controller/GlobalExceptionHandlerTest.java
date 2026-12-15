package com.example.nisfrontend.controller;

import com.example.nisfrontend.config.SecurityConfig;
import com.example.nisfrontend.service.SiteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(SiteController.class)
@Import(SecurityConfig.class)
@WithMockUser
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SiteService siteService;

    private void backendThrows(Throwable error) {
        when(siteService.getSites(anyInt(), anyInt(), any(), any())).thenThrow(error);
    }

    @Test
    void backendNotFound_showsNotFoundPage() throws Exception {
        backendThrows(HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, new byte[0], null));

        mockMvc.perform(get("/sites"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("The requested item was not found.")));
    }

    @Test
    void backendUnavailable_showsServiceUnavailablePage() throws Exception {
        backendThrows(new ResourceAccessException("Connection refused"));

        mockMvc.perform(get("/sites"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("The backend service is not available.")));
    }

    @Test
    void backendServerError_showsBadGatewayPage() throws Exception {
        backendThrows(HttpServerErrorException.create(
                HttpStatus.INTERNAL_SERVER_ERROR, "Server Error", HttpHeaders.EMPTY, new byte[0], null));

        mockMvc.perform(get("/sites"))
                .andExpect(status().isBadGateway())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("The backend returned an unexpected response.")));
    }

    @Test
    void unreadableBackendResponse_showsBadGatewayPage() throws Exception {
        backendThrows(new RestClientException("Error while extracting response"));

        mockMvc.perform(get("/sites"))
                .andExpect(status().isBadGateway())
                .andExpect(view().name("error"));
    }

    @Test
    void errorPage_doesNotLeakStackTraceOrExceptionDetails() throws Exception {
        backendThrows(new ResourceAccessException("secret-internal-detail"));

        mockMvc.perform(get("/sites"))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("secret-internal-detail"))))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("ResourceAccessException"))));
    }

    @Test
    void backendUnauthorized_invalidatesSessionAndRedirectsToLogin() throws Exception {
        backendThrows(HttpClientErrorException.create(
                HttpStatus.UNAUTHORIZED, "Unauthorized", HttpHeaders.EMPTY, new byte[0], null));
        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get("/sites").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?expired"));

        assertThat(session.isInvalid()).isTrue();
    }
}