package com.tekna.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UpdateUserInput {

    @NotNull(message = "User ID is required for update")
    private UUID id;

    @NotNull(message = "Role ID is required")
    private UUID roleId;

    @NotBlank(message = "Email is required")
    @Email(message = "Username must be a valid email address")
    @Size(max = 100, message = "Username cannot exceed 100 characters")
    private String username;

    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    private String password;

    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    @NotNull(message = "Active status is required")
    private Boolean isActive;
}
