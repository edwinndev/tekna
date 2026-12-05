package com.tekna.api.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UserFilterInput {

    private String username;
    private String firstName;
    private String lastName;
    private UUID roleId;
    private Boolean isActive;
}
