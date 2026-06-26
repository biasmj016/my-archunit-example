package com.abcms.archunit.user.service;

import com.abcms.archunit.user.model.User;
import com.abcms.archunit.user.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String name, String email) {
        long id = System.nanoTime();
        return userRepository.save(new User(id, name, email));
    }

    public User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }
}
