package com.tekna.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class UpdateStockMovementInput {

    @NotNull(message = "Stock movement ID is required for update")
    private UUID id;

    @DecimalMin(value = "0.0", message = "Unit price must be zero or positive")
    private BigDecimal unitPrice;
}
