package com.io.tms.service.auth.impl;

import com.io.tms.dto.auth.AuthRequest;
import com.io.tms.dto.auth.AuthResponse;
import com.io.tms.dto.auth.LoginRequest;
import com.io.tms.entity.User;
import com.io.tms.exception.EmailAlreadyExistsException;
import com.io.tms.exception.UserNotFoundException;
import com.io.tms.repositroy.UserRepository;
import com.io.tms.service.auth.AuthService;
import com.io.tms.service.auth.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;


    @Override
    public AuthResponse register(AuthRequest request) {

        if(userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        AuthResponse response = new AuthResponse();
        response.setId(savedUser.getId());
        response.setName(savedUser.getName());
        response.setEmail(savedUser.getEmail());
        response.setMessage("User registered successfully.");

        return response;
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UserNotFoundException("Invalid email or password."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UserNotFoundException("Invalid email or password.");
        }

        // Generate JWT Token
        String token = jwtService.generateToken(user.getEmail());

        AuthResponse response = new AuthResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setMessage("Login successful.");
        response.setToken(token);

        return response;
    }
}