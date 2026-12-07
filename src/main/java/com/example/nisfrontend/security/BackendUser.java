package com.example.nisfrontend.security;

public record BackendUser(String username, String password) {

    @Override
    public String toString() {
        return "BackendUser[username=" + username + "]";
    }
}
