package com.rentsvideo.controller;

import com.rentsvideo.dto.AuthResponse;
import com.rentsvideo.dto.UserLoginRequest;
import com.rentsvideo.dto.UserRegistrationRequest;
import com.rentsvideo.dto.UserRegistrationResponse;
import com.rentsvideo.entity.User;
import com.rentsvideo.exception.UnauthorizedException;
import com.rentsvideo.security.JwtService;
import com.rentsvideo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final JwtService jwtService;

    /**
     * Public endpoint: Register a new user
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<UserRegistrationResponse> register(@RequestBody UserRegistrationRequest request) {
        UserRegistrationResponse response = userService.registerUser(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Public endpoint: Login user and receive JWT token
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody UserLoginRequest request) {
        User user = userService.getUserByEmail(request.getEmail());

        if (!userService.validatePassword(user, request.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtService.generateToken(user);
        AuthResponse response = new AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().name(),
                "Login successful"
        );

        return ResponseEntity.ok(response);
    }
}
