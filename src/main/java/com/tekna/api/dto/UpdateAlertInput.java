package com.tekna.api.dto;

import com.tekna.api.entity.AlertStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UpdateAlertInput {

    @NotNull(message = "Alert ID is required for update")
    private UUID id;

    @NotNull(message = "Stock recorded is required")
    @Min(value = 0, message = "Stock recorded cannot be negative")
    private Integer stockRecorded;

    @NotNull(message = "Minimum stock snapshot is required")
    @Min(value = 0, message = "Minimum stock snapshot cannot be negative")
    private Integer minStockSnapshot;

    @NotNull(message = "Alert status is required")
    private AlertStatus status;
}
