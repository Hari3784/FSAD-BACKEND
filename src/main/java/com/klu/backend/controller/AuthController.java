package com.klu.backend.controller;

import com.klu.backend.dto.UserDTO;
import com.klu.backend.dto.UserLoginDTO;
import com.klu.backend.dto.UserRegistrationDTO;
import com.klu.backend.model.User;
import com.klu.backend.repository.UserRepository;
import com.klu.backend.config.JwtUtil;
import com.klu.backend.service.EmailService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Authentication", description = "Endpoints for user registration and login")
public class AuthController {

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user and sends a welcome email")
    public ResponseEntity<?> register(@RequestBody UserRegistrationDTO registrationDTO) {
        // Map DTO to Entity
        User user = modelMapper.map(registrationDTO, User.class);

        // Encrypt password
        user.setPassword(encoder.encode(user.getPassword()));

        userRepository.save(user);

        // Send Welcome Email
        emailService.sendWelcomeEmail(user.getEmail(), user.getName());

        Map<String, String> response = new HashMap<>();
        response.put("message", "User Registered Successfully");
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates user and returns JWT token and user details")
    public ResponseEntity<?> login(@RequestBody UserLoginDTO loginDTO) {
        // Authenticate user
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getEmail(),
                        loginDTO.getPassword()
                )
        );

        // Generate token
        String token = jwtUtil.generateToken(loginDTO.getEmail());
        
        // Fetch full user and map to DTO
        User fullUser = userRepository.findByEmail(loginDTO.getEmail());
        UserDTO userDTO = modelMapper.map(fullUser, UserDTO.class);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", userDTO);

        return ResponseEntity.ok(response);
    }
}