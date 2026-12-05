package com.tekna.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UpdateBrandInput extends CreateBrandInput {

    @NotNull(message = "Brand ID is required for update")
    private UUID id;
}
