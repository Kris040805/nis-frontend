package com.example.nisfrontend.dto.response;

import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SiteResponse(
        Long id,
        String siteCode,
        String name,
        String address,
        String city,
        String countryCode,
        BigDecimal latitude,
        BigDecimal longitude,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
