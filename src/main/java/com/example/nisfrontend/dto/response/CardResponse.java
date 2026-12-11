package com.example.nisfrontend.dto.response;

import java.time.LocalDateTime;

public record CardResponse(
        Long id,
        Long slotId,
        String partNumber,
        String serialNumber,
        String cardType,
        Integer portCount,
        String hardwareRevision,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
