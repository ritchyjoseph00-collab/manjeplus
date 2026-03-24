package com.manjeplus.config;

import com.manjeplus.model.User;
import com.manjeplus.model.enums.Role;
import com.manjeplus.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Cree l'administrateur par defaut au demarrage si absent.
 * Login: admin@manjeplus.ht / admin123
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@manjeplus.ht")) {
            User admin = User.builder()
                    .name("Administrateur ManJeplus")
                    .email("admin@manjeplus.ht")
                    .password(passwordEncoder.encode("admin123"))
                    .phone("+509 0000 0000")
                    .role(Role.ADMIN)
                    .active(true)
                    .firstLogin(false)
                    .build();
            userRepository.save(admin);
            logger.info("=== Admin par defaut cree : admin@manjeplus.ht / admin123 ===");
        }
    }
}