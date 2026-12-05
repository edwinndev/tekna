package com.tekna.api.dto;

import com.tekna.api.entity.MovementType;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class StockMovementFilterInput {

    private UUID inventoryMovementId;
    private UUID productId;
    private UUID warehouseId;
    private MovementType movementType;
    private Instant startDate;
    private Instant endDate;
}
