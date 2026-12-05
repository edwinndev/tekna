package com.tekna.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UpdateWarehouseInput extends CreateWarehouseInput {

    @NotNull(message = "Warehouse ID is required for update")
    private UUID id;
}
