package com.omnimart.auth.dto;

import com.omnimart.auth.enums.UserRoles;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long expiresInMs,
        String email,
        UserRoles role
) {
}
