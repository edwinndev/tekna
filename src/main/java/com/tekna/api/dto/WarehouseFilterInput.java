package com.tekna.api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WarehouseFilterInput {

    private String code;
    private String name;
    private Boolean isActive;
}
