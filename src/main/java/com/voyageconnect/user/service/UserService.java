package com.voyageconnect.user.service;

import com.voyageconnect.user.User;

public interface UserService {
    User register(User user, String rawPassword);
    User findById(Long id);
    User findByUsername(String username);
}