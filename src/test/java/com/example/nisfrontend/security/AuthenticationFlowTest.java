package com.example.nisfrontend.security;

import com.example.nisfrontend.client.BackendClient;
import com.example.nisfrontend.config.SecurityConfig;
import com.example.nisfrontend.controller.LoginController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(LoginController.class)
@Import({SecurityConfig.class, BackendAuthenticationProvider.class})
class AuthenticationFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BackendClient backendClient;

    @Test
    void protectedPageWithoutLoginRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/sites"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void loginPageIsAvailableWithoutLogin() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"_csrf\"")));
    }

    @Test
    void loginWithValidCredentialsRedirectsToSites() throws Exception {
        when(backendClient.checkCredentials("ivan", "secret")).thenReturn(true);

        mockMvc.perform(formLogin().user("ivan").password("secret"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/sites"))
                .andExpect(authenticated().withAuthenticationPrincipal(new BackendUser("ivan", "secret")));
    }

    @Test
    void loginWithInvalidCredentialsRedirectsToLoginError() throws Exception {
        when(backendClient.checkCredentials("ivan", "wrong")).thenReturn(false);

        mockMvc.perform(formLogin().user("ivan").password("wrong"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
    }

    @Test
    void loginWithoutCsrfTokenIsForbidden() throws Exception {
        mockMvc.perform(post("/login").param("username", "ivan").param("password", "secret"))
                .andExpect(status().isForbidden());
    }

    @Test
    void logoutEndsSessionAndProtectedPageIsClosedAgain() throws Exception {
        when(backendClient.checkCredentials("ivan", "secret")).thenReturn(true);
        MockHttpSession session = (MockHttpSession) mockMvc
                .perform(formLogin().user("ivan").password("secret"))
                .andReturn().getRequest().getSession();

        mockMvc.perform(get("/sites").session(session))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        mockMvc.perform(get("/sites").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void login_whenBackendUnavailable_redirectsToUnavailableMessage() throws Exception {
        when(backendClient.checkCredentials("ivan", "secret"))
                .thenThrow(new ResourceAccessException("Connection refused"));

        mockMvc.perform(formLogin().user("ivan").password("secret"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?unavailable"))
                .andExpect(unauthenticated());
    }

}