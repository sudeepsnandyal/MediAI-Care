package com.mediai.service;

import com.mediai.dto.*;
import com.mediai.entity.User;
import com.mediai.repository.UserRepository;
import com.mediai.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserDetailsService userDetailsService;

    public ApiResponse<AuthResponse> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ApiResponse.error("Email already registered!");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setGender(request.getGender());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setRole(request.getRole() != null ? request.getRole() : User.Role.PATIENT);
        user.setIsVerified(true);
        user.setIsActive(true);

        userRepository.save(user);

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());
        AuthResponse authResponse = new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole().name());

        return ApiResponse.success("Registration successful!", authResponse);
    }

    public ApiResponse<AuthResponse> login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            return ApiResponse.error("Invalid email or password!");
        }

        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getIsActive()) {
            return ApiResponse.error("Account is deactivated. Please contact support.");
        }

        String token = jwtUtils.generateToken(user.getEmail(), user.getRole().name());
        AuthResponse authResponse = new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole().name());

        return ApiResponse.success("Login successful!", authResponse);
    }

    public ApiResponse<User> getProfile(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPassword(null);
        return ApiResponse.success("Profile fetched", user);
    }

    public ApiResponse<User> updateProfile(String email, User updatedUser) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

        if (updatedUser.getName() != null) user.setName(updatedUser.getName());
        if (updatedUser.getPhone() != null) user.setPhone(updatedUser.getPhone());
        if (updatedUser.getGender() != null) user.setGender(updatedUser.getGender());
        if (updatedUser.getAddress() != null) user.setAddress(updatedUser.getAddress());
        if (updatedUser.getCity() != null) user.setCity(updatedUser.getCity());

        userRepository.save(user);
        user.setPassword(null);
        return ApiResponse.success("Profile updated successfully!", user);
    }
}
