package com.nexora.order.dto;

import com.nexora.order.entity.InventoryState;

public record InventoryWorkItem(
    Long productId,
    Integer quantity,
    InventoryState state
) {
}
