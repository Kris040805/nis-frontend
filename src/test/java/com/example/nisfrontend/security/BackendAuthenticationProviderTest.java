package com.example.nisfrontend.security;

import com.example.nisfrontend.client.BackendClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.client.ResourceAccessException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BackendAuthenticationProviderTest {

    @Mock
    private BackendClient backendClient;

    @InjectMocks
    private BackendAuthenticationProvider provider;

    @Test
    void authenticateWithValidCredentialsReturnsAuthenticatedBackendUser() {
        when(backendClient.checkCredentials("ivan", "secret")).thenReturn(true);
        Authentication result = provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("ivan", "secret")
        );

        assertThat(result.isAuthenticated()).isTrue();
        assertThat(result.getPrincipal()).isEqualTo(new BackendUser("ivan", "secret"));
        assertThat(result.getPrincipal().toString()).doesNotContain("secret");
    }

    @Test
    void authenticateWithInvalidCredentialsThrowsBadCredentials() {
        when(backendClient.checkCredentials("ivan", "wrong")).thenReturn(false);

        assertThatThrownBy(() -> provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("ivan", "wrong")
        )).isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void supportsUsernamePasswordTokenReturnsTrue() {
        assertThat(provider.supports(UsernamePasswordAuthenticationToken.class)).isTrue();
    }

    @Test
    void authenticate_whenBackendUnavailable_throwsAuthenticationServiceException() {
        when(backendClient.checkCredentials("ivan", "secret"))
                .thenThrow(new ResourceAccessException("Connection refused"));

        assertThatThrownBy(() -> provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("ivan", "secret")))
                .isInstanceOf(AuthenticationServiceException.class)
                .hasMessageNotContaining("secret");
    }

}
