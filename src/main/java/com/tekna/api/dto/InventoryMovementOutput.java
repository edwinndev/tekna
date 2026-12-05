package com.tekna.api.dto;

import com.tekna.api.entity.MovementType;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class InventoryMovementOutput {

    private UUID id;
    private UUID supplierId;
    private String supplierName;
    private UUID warehouseId;
    private String warehouseName;
    private UUID userId;
    private String username;
    private MovementType movementType;
    private String documentNumber;
    private Instant movementDate;
    private String reason;
    private String notes;
    private List<StockMovementOutput> items;
    private Instant createdAt;
    private Instant updatedAt;
}
