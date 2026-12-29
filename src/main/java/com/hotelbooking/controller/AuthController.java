
package com.hotelbooking.controller;

import com.hotelbooking.dto.auth.LoginRequest;
import com.hotelbooking.dto.auth.RegisterRequest;
import com.hotelbooking.dto.auth.TokenResponse;
import com.hotelbooking.dto.auth.UserResponse;
import com.hotelbooking.entity.Role;
import com.hotelbooking.entity.User;
import com.hotelbooking.repository.UserRepository;

import java.time.Instant;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthController(
            UserRepository users,
            PasswordEncoder passwords,
            JwtEncoder jwt) {
        this.users = users;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest in) {

        var email = in.email().trim().toLowerCase();

        var user = users.findByEmail(email)
                .filter(u -> passwords.matches(in.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Wrong email or password"
                ));

        var now = Instant.now();

        var claims = JwtClaimsSet.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(8 * 3600))
                .build();

        var header = JwsHeader.with(MacAlgorithm.HS256).build();

        return new TokenResponse(
                jwt.encode(JwtEncoderParameters.from(header, claims))
                        .getTokenValue(),
                user.getRole().name()
        );
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
            @Valid @RequestBody RegisterRequest in) {

        var email = in.email().trim().toLowerCase();

        if (users.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        // Only CUSTOMER and HOTEL_OWNER registration is permitted.
        var role = in.role() == Role.HOTEL_OWNER
                ? Role.HOTEL_OWNER
                : Role.CUSTOMER;

        var user = User.builder()
                .fullName(in.fullName().trim())
                .email(email)
                .phone(in.phone())
                .password(passwords.encode(in.password()))
                .role(role)
                .build();

        return UserResponse.of(users.save(user));
    }
}
