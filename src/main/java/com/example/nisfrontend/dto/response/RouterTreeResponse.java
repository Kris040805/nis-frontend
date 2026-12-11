package com.example.nisfrontend.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record RouterTreeResponse(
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
        LocalDateTime updatedAt,
        List<ShelfTreeResponse> shelves
) {}
