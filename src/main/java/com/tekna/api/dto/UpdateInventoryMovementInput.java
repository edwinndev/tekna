package com.tekna.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class UpdateInventoryMovementInput {

    @NotNull(message = "Inventory movement ID is required for update")
    private UUID id;

    private UUID supplierId;

    @NotNull(message = "Warehouse ID is required")
    private UUID warehouseId;

    @Size(max = 100, message = "Document number cannot exceed 100 characters")
    private String documentNumber;

    private Instant movementDate;

    @Size(max = 255, message = "Reason cannot exceed 255 characters")
    private String reason;

    private String notes;
}
