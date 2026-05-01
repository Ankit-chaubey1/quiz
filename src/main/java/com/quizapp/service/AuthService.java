package com.quizapp.service;

import com.quizapp.dto.LoginRequest;
import com.quizapp.dto.SignupRequest;
import com.quizapp.entity.User;
import com.quizapp.repository.UserRepository;
import com.quizapp.security.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtils jwtUtils; // <--- Ye line add karo
    public String registerUser(SignupRequest signupRequest) {
        log.info("Registering new user: {}", signupRequest.getUsername());

        // Check if user already exists
        if(userRepository.findByUsername(signupRequest.getUsername()).isPresent()) {
            log.error("Username {} is already taken", signupRequest.getUsername());
            throw new RuntimeException("Error: Username is already taken!");
        }

        // Create new User entity
        User user = new User();
        user.setUsername(signupRequest.getUsername());
        user.setFullName(signupRequest.getFullName());

        // Password ko encrypt karke save karna hai
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));

        // Role set karna (Default ROLE_USER, agar admin banana hai toh logic yahan aayega)
        if(signupRequest.getRole() != null && signupRequest.getRole().equalsIgnoreCase("ADMIN")) {
            user.setRole("ROLE_ADMIN");
        } else {
            user.setRole("ROLE_USER");
        }

        userRepository.save(user);
        log.info("User {} registered successfully with role {}", user.getUsername(), user.getRole());
        return "User registered successfully!";
    }
    public String loginUser(LoginRequest loginRequest) {
        log.info("Login attempt for user: {}", loginRequest.getUsername());

        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // Password match check
        if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            log.info("Login successful for: {}", user.getUsername());

            return jwtUtils.generateToken(user.getUsername());
        } else {
            log.error("Invalid password for user: {}", user.getUsername());
            throw new RuntimeException("Invalid credentials!");
        }
    }
}


