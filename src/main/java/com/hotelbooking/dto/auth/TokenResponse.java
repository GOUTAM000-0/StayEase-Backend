
package com.hotelbooking.dto.auth;

public record TokenResponse(
        String token,
        String role
) {}
