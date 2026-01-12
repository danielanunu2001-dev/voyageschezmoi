package com.voyageconnect.config;

import com.voyageconnect.user.Role;
import com.voyageconnect.user.RoleRepository;
import com.voyageconnect.user.User;
import com.voyageconnect.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Optional;

@Component
public class AdminInitializerRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializerRunner.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${APP_ADMIN_PASSWORD:}")
    private String adminPassword;

    public AdminInitializerRunner(UserRepository userRepository, RoleRepository roleRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));
        Role clientRole = roleRepository.findByName("ROLE_CLIENT").orElseGet(() -> roleRepository.save(new Role("ROLE_CLIENT")));

        Optional<User> adminOpt = userRepository.findByUsername("admin");
        if (adminOpt.isPresent()) {
            log.info("Admin user already exists. Skipping creation.");
            return;
        }

        if (adminPassword == null || adminPassword.isBlank()) {
            log.warn("No admin password set in env APP_ADMIN_PASSWORD. Admin user will not be created automatically.");
            return;
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@voyageconnect.com");
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRoles(new HashSet<>(){{ add(adminRole); add(clientRole); }});
        userRepository.save(admin);
        log.info("Created admin user 'admin' with ROLE_ADMIN");
    }
}
