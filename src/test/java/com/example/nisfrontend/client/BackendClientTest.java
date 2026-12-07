package com.example.nisfrontend.client;

import com.example.nisfrontend.config.RestClientConfig;
import com.example.nisfrontend.dto.response.PageResponse;
import com.example.nisfrontend.dto.response.SiteResponse;
import com.example.nisfrontend.security.BackendUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class BackendClientTest {

    private static final String BASE_URL = "http://localhost:8080";

    private MockRestServiceServer server;
    private BackendClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = new RestClientConfig().backendRestClient(builder, BASE_URL);
        client = new BackendClient(restClient);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private static String basic(String username, String password) {
        return "Basic " + Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void checkCredentialsWhenBackendReturns200ReturnsTrue() {
        server.expect(requestTo(BASE_URL + "/api/v1/sites?size=1"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, basic("ivan", "secret")))
                .andRespond(withSuccess());

        assertThat(client.checkCredentials("ivan", "secret")).isTrue();
        server.verify();
    }

    @Test
    void checkCredentialsWhenBackendReturns401ReturnsFalse() {
        server.expect(requestTo(BASE_URL + "/api/v1/sites?size=1"))
                .andRespond(withStatus(org.springframework.http.HttpStatus.UNAUTHORIZED));

        assertThat(client.checkCredentials("ivan", "wrong")).isFalse();
        server.verify();
    }

    @Test
    void checkCredentialsWhenBackendFailsPropagatesException() {
        server.expect(requestTo(BASE_URL + "/api/v1/sites?size=1"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.checkCredentials("ivan", "secret"))
                .isInstanceOf(HttpServerErrorException.class);
    }

    @Test
    void getSitesWhenUserLoggedInSendsHisCredentialsAndParsesResponse() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        new BackendUser("ivan", "secret"), null, List.of()));
        server.expect(requestTo(BASE_URL + "/api/v1/sites?page=0&size=10"))
                .andExpect(header(HttpHeaders.AUTHORIZATION, basic("ivan", "secret")))
                .andRespond(withSuccess("""
                        {"items":[],"page":0,"size":10,"totalElements":0,"totalPages":0}
                        """, MediaType.APPLICATION_JSON));

        PageResponse<SiteResponse> page = client.getSites(0, 10, null, null);

        assertThat(page.items()).isEmpty();
        assertThat(page.totalPages()).isZero();
        server.verify();
    }

    @Test
    void getSitesWhenNoUserLoggedInSendsNoAuthorizationHeader() {
        server.expect(requestTo(BASE_URL + "/api/v1/sites?page=0&size=10"))
                .andExpect(headerDoesNotExist(HttpHeaders.AUTHORIZATION))
                .andRespond(withSuccess("""
                        {"items":[],"page":0,"size":10,"totalElements":0,"totalPages":0}
                        """, MediaType.APPLICATION_JSON));

        client.getSites(0, 10, null, null);

        server.verify();
    }
}