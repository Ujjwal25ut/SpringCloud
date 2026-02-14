package com.ujjwal.springcloud.inventoryservice.service;

import com.ujjwal.springcloud.inventoryservice.dto.InventoryDto;
import com.ujjwal.springcloud.inventoryservice.model.Inventory;
import com.ujjwal.springcloud.inventoryservice.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public InventoryDto checkStock(Long productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Inventory not found for product: " + productId));
        return toDto(inventory);
    }

    @Transactional
    public InventoryDto addStock(Long productId, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElse(new Inventory(productId, 0));
        inventory.setQuantity(inventory.getQuantity() + quantity);
        return toDto(inventoryRepository.save(inventory));
    }

    @Transactional
    public InventoryDto deductStock(Long productId, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Inventory not found for product: " + productId));
        if (inventory.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for product: " + productId
                    + ". Available: " + inventory.getQuantity() + ", Requested: " + quantity);
        }
        inventory.setQuantity(inventory.getQuantity() - quantity);
        return toDto(inventoryRepository.save(inventory));
    }

    private InventoryDto toDto(Inventory inventory) {
        return new InventoryDto(
                inventory.getId(),
                inventory.getProductId(),
                inventory.getQuantity(),
                inventory.getQuantity() > 0
        );
    }
}
