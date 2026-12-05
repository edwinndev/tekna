package com.tekna.api.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class WarehouseOutput {

    private UUID id;
    private String code;
    private String name;
    private String address;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}
