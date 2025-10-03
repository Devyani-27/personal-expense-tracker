package com.example.expensetracker.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.UserRepository;
import com.example.expensetracker.security.JwtUtil;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired 
    private UserRepository userRepo;

    @Autowired 
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // Registration endpoint
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user){
        if(userRepo.findByUsername(user.getUsername()).isPresent()){
            return ResponseEntity.badRequest().body(Map.of("error","Username already exists"));
        }
        if(userRepo.findByEmail(user.getEmail()).isPresent()){
            return ResponseEntity.badRequest().body(Map.of("error","Email already exists"));
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepo.save(user);

        // Generate JWT token after registration
        String token = jwtUtil.generateToken(user.getUsername());

        return ResponseEntity.ok(Map.of(
                "message","User registered successfully",
                "username", user.getUsername(),
                "email", user.getEmail(),
                "token", token
        ));
    }

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user){
        User existing = userRepo.findByUsername(user.getUsername()).orElse(null);

        if(existing == null || !passwordEncoder.matches(user.getPassword(), existing.getPassword())){
            return ResponseEntity.status(401).body(Map.of("error","Invalid credentials"));
        }

        // Generate JWT token on login
        String token = jwtUtil.generateToken(existing.getUsername());

        return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "username", existing.getUsername(),
                "email", existing.getEmail(),
                "token", token
        ));
    }
}
