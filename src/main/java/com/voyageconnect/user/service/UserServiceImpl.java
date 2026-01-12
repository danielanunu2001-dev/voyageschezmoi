package com.voyageconnect.user.service;

import com.voyageconnect.common.exception.NotFoundException;
import com.voyageconnect.user.Role;
import com.voyageconnect.user.RoleRepository;
import com.voyageconnect.user.User;
import com.voyageconnect.user.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;

/**
 * User-related business logic (registration, lookup)
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User register(User user, String rawPassword) {
        // encode password and set default role
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            roleRepository.findByName("ROLE_CLIENT").ifPresent(role -> user.setRoles(new HashSet<>() {{ add(role); }}));
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new NotFoundException("User not found: " + username));
    }
}