package com.hotelbooking.controller;

import com.hotelbooking.dto.Dtos.*;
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

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthController(UserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
        this.users = users; this.passwords = passwords; this.jwt = jwt;
    }

    @PostMapping("/login")
    public Token login(@RequestBody Login in) {
        var user = users.findByEmail(String.valueOf(in.email()).trim().toLowerCase())
                .filter(u -> in.password() != null && passwords.matches(in.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        var claims = JwtClaimsSet.builder().subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(8 * 3600)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return new Token(jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue(),
                user.getRole().name());
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserView register(@Valid @RequestBody Register in) {
        var email = in.email().trim().toLowerCase();
        if (users.findByEmail(email).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        // never trust the client with ADMIN or HOTEL_STAFF
        var role = in.role() == Role.HOTEL_OWNER ? Role.HOTEL_OWNER : Role.CUSTOMER;
        var user = User.builder().fullName(in.fullName().trim()).email(email)
                .phone(in.phone()).password(passwords.encode(in.password()))
                .role(role).build();
        return UserView.of(users.save(user));
    }
}
