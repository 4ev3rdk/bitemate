
package com.bitemate.service;

import com.bitemate.entity.User;
import com.bitemate.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

// Contains the business logic related to users.
@Service
public class UserService {

    private final UserRepository userRepository;

    // BCrypt converts plain-text passwords into secure password hashes.
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    // Constructor injection: Spring provides UserRepository automatically.
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Hashes the password and saves the new user in the database.
    public User registerUser(User user) {

        user.setEmail(user.getEmail().trim().toLowerCase());

        // Convert the original password into a BCrypt hash.
        String hashedPassword = passwordEncoder.encode(user.getPassword());

        // Store the hashed password instead of the original password.
        user.setPassword(hashedPassword);

        // Save the user record in MySQL.
        return userRepository.save(user);
    }

    // Finds an existing user using their email address.
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase());
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    // Checks a submitted password without ever comparing or returning plain text from storage.
    public Optional<User> authenticate(String email, String password) {
        return findByEmail(email)
                .filter(user -> passwordEncoder.matches(password, user.getPassword()));
    }

    public User updateProfile(User user, String name, String email) {
        user.setName(name.trim());
        user.setEmail(email.trim().toLowerCase());
        return userRepository.save(user);
    }

    public boolean passwordMatches(User user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}

