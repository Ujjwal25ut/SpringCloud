package com.ujjwal.springcloud.inventoryservice.dto;

public record InventoryDto(
        Long id,
        Long productId,
        Integer quantity,
        boolean inStock
) {}
