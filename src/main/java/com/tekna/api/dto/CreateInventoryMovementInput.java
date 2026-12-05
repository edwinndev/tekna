package com.tekna.api.dto;

import com.tekna.api.entity.MovementType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CreateInventoryMovementInput {

    private UUID supplierId;

    @NotNull(message = "Warehouse ID is required")
    private UUID warehouseId;

    @NotNull(message = "Movement type is required (ENTRY or EXIT)")
    private MovementType movementType;

    @Size(max = 100, message = "Document number cannot exceed 100 characters")
    private String documentNumber;

    private Instant movementDate;

    @Size(max = 255, message = "Reason cannot exceed 255 characters")
    private String reason;

    private String notes;

    @Valid
    @NotEmpty(message = "At least one stock movement item is required")
    private List<CreateStockMovementItemInput> items;
}
