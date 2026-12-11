package com.example.nisfrontend.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ShelfTreeResponse(
        Long id,
        Long routerId,
        Integer shelfNumber,
        String shelfType,
        String serialNumber,
        Integer totalSlots,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<SlotTreeResponse> slots
) {}
