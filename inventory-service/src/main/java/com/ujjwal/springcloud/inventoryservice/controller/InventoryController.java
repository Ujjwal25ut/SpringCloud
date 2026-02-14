package com.ujjwal.springcloud.inventoryservice.controller;

import com.ujjwal.springcloud.inventoryservice.dto.InventoryDto;
import com.ujjwal.springcloud.inventoryservice.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public InventoryDto checkStock(@PathVariable Long productId) {
        return inventoryService.checkStock(productId);
    }

    @PostMapping("/{productId}/add")
    public InventoryDto addStock(@PathVariable Long productId, @RequestParam Integer quantity) {
        return inventoryService.addStock(productId, quantity);
    }

    @PostMapping("/{productId}/deduct")
    public ResponseEntity<InventoryDto> deductStock(@PathVariable Long productId, @RequestParam Integer quantity) {
        return ResponseEntity.ok(inventoryService.deductStock(productId, quantity));
    }
}
