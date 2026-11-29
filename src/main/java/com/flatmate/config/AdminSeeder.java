package com.flatmate.config;

import com.flatmate.model.User;
import com.flatmate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder,
                       @Value("${app.admin.email:}") String email,
                       @Value("${app.admin.password:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        String e = email.trim().toLowerCase();
        if (users.findByEmail(e).isPresent()) {
            return;
        }
        User admin = new User();
        admin.setEmail(e);
        admin.setPasswordHash(encoder.encode(password));
        admin.setRole("ADMIN");
        admin.setVerified(true);
        users.save(admin);
    }
}
