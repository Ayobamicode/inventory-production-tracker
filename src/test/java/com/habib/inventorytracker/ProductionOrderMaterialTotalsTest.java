package com.habib.inventorytracker;

import com.habib.inventorytracker.InventoryProductionTrackerApplication.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ProductionOrderMaterialTotalsTest {
    @Autowired InventoryRepository inventoryRepo;
    @Autowired BillOfMaterialRepository bomRepo;
    @Autowired ProductionOrderRepository orderRepo;
    @Autowired NotificationRepository notificationRepo;
    @Autowired ProductionOrderService orderService;

    @BeforeEach
    void cleanDb() {
        orderRepo.deleteAll();
        bomRepo.deleteAll();
        inventoryRepo.deleteAll();
        notificationRepo.deleteAll();
        inventoryRepo.save(new InventoryItem(1L, "Steel", 10, "A"));
    }

    @Test
    void duplicateMaterialRowsCannotOverdrawStock() {
        bomRepo.save(new BillOfMaterial(null, "Widget", "Steel", 6));
        bomRepo.save(new BillOfMaterial(null, "Widget", "Steel", 6));
        assertThrows(RuntimeException.class, () -> orderService.saveOrder(
                new ProductionOrder(200L, "Widget", 1, "COMPLETED", null)));
        assertEquals(10, inventoryRepo.findById(1L).orElseThrow().getQuantity());
        assertFalse(orderRepo.existsById(200L));
    }

    @Test
    void duplicateMaterialRowsConsumeCombinedQuantity() {
        bomRepo.save(new BillOfMaterial(null, "Widget", "Steel", 2));
        bomRepo.save(new BillOfMaterial(null, "Widget", "Steel", 3));
        orderService.saveOrder(new ProductionOrder(200L, "Widget", 2, "COMPLETED", null));
        assertEquals(0, inventoryRepo.findById(1L).orElseThrow().getQuantity());
    }

    @Test
    void negativeOrderQuantityCannotIncreaseStock() {
        bomRepo.save(new BillOfMaterial(null, "Widget", "Steel", 2));
        assertThrows(IllegalArgumentException.class, () -> orderService.saveOrder(
                new ProductionOrder(200L, "Widget", -1, "COMPLETED", null)));
        assertEquals(10, inventoryRepo.findById(1L).orElseThrow().getQuantity());
    }
}
