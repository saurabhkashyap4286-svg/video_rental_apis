package com.rentsvideo.controller;

import com.rentsvideo.dto.UserLoginResponse;
import com.rentsvideo.dto.UserRegistrationRequest;
import com.rentsvideo.dto.UserRegistrationResponse;
import com.rentsvideo.entity.User;
import com.rentsvideo.exception.UnauthorizedException;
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
     * Public endpoint: Login user (returns user details if Basic Auth is valid)
     * GET /api/auth/login
     */
    @GetMapping("/login")
    public ResponseEntity<UserLoginResponse> login(@RequestParam String email, @RequestParam String password) {
        User user = userService.getUserByEmail(email);
        
        if (!userService.validatePassword(user, password)) {
            throw new UnauthorizedException("Invalid email or password");
        }

        UserLoginResponse response = new UserLoginResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().toString(),
                "Login successful"
        );

        return ResponseEntity.ok(response);
    }
}
