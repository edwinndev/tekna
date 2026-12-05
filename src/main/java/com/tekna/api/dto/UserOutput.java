package com.tekna.api.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class UserOutput {

    private UUID id;
    private UUID roleId;
    private String roleName;
    private String role;
    private String username;
    private String firstName;
    private String lastName;
    private Boolean isActive;
    private Instant createdAt;
    private Instant updatedAt;
}
