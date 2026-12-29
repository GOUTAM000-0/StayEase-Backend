
package com.hotelbooking.dto.auth;

import com.hotelbooking.entity.User;
import com.hotelbooking.entity.Role;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role
) {
    public static UserResponse of(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
