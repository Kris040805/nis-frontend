package com.example.nisfrontend.dto.response;

import java.time.LocalDateTime;

public record SlotTreeResponse(
        Long id,
        Long shelfId,
        Integer slotNumber,
        String slotType,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        CardResponse card
) {
}
