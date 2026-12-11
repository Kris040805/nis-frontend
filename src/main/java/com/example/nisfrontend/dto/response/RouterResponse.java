package com.example.nisfrontend.dto.response;

import java.time.LocalDateTime;

public record RouterResponse(
        Long id,
        Long siteId,
        String hostname,
        String vendor,
        String model,
        String serialNumber,
        String managementIp,
        String softwareVersion,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
