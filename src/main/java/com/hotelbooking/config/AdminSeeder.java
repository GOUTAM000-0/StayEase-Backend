package com.hotelbooking.config;

import com.hotelbooking.entity.*;
import com.hotelbooking.entity.Role;
import com.hotelbooking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {
    @Bean CommandLineRunner seedAdmin(UserRepository users, PasswordEncoder passwords,
                                      @Value("${app.admin-email}") String email, @Value("${app.admin-password}") String password) {
        return args -> {
            var mail = email.trim().toLowerCase();
            if (users.findByEmail(mail).isPresent()) return;
            var admin = new User();
            admin.setFullName("Main admin");
            admin.setEmail(mail);
            admin.setPassword(passwords.encode(password));
            admin.setRole(Role.ADMIN);
            users.save(admin);
        };
    }
}
