package com.example.nisfrontend.security;

import com.example.nisfrontend.client.BackendClient;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BackendAuthenticationProvider implements AuthenticationProvider {

    private final BackendClient backendClient;

    public BackendAuthenticationProvider(BackendClient backendClient) {
        this.backendClient = backendClient;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        if (!backendClient.checkCredentials(username, password)) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return UsernamePasswordAuthenticationToken.authenticated(
                new BackendUser(username, password), null, List.of()
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
