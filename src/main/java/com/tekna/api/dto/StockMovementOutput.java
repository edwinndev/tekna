package com.tekna.api.dto;

import com.tekna.api.entity.MovementType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class StockMovementOutput {

    private UUID id;
    private UUID inventoryMovementId;
    private MovementType movementType;
    private String documentNumber;
    private Instant movementDate;
    private UUID productId;
    private String productName;
    private String productSku;
    private UUID warehouseId;
    private String warehouseName;
    private Integer quantity;
    private Integer previousStock;
    private Integer newStock;
    private BigDecimal unitPrice;
    private Instant createdAt;
    private Instant updatedAt;
}
