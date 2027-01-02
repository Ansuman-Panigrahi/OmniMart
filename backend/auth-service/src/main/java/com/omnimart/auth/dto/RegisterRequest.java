package com.omnimart.auth.dto;

import com.omnimart.auth.enums.UserRoles;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
       @NotBlank @Size(min=4,max = 48,message = "Full Name must be between 4-48 characters!") String fullName,
       @NotBlank(message = "Email is required!") @Email(message = "Please use a valid mail!") String email,
       @NotBlank @Size(min = 8, message = "Password must be at least 8 characters!") String password,
       @NotNull(message = "User Role is required!") UserRoles role
){};