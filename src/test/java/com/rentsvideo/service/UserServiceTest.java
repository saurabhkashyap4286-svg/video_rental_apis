package com.rentsvideo.service;

import com.rentsvideo.dto.UserRegistrationRequest;
import com.rentsvideo.dto.UserRegistrationResponse;
import com.rentsvideo.entity.User;
import com.rentsvideo.exception.InvalidInputException;
import com.rentsvideo.exception.ResourceNotFoundException;
import com.rentsvideo.exception.UserAlreadyExistsException;
import com.rentsvideo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private UserRegistrationRequest registrationRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        registrationRequest = new UserRegistrationRequest();
        registrationRequest.setEmail("test@example.com");
        registrationRequest.setPassword("password123");
        registrationRequest.setFirstName("John");
        registrationRequest.setLastName("Doe");
        registrationRequest.setRole(User.Role.CUSTOMER);

        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedPassword");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setRole(User.Role.CUSTOMER);
    }

    @Test
    void testRegisterUserSuccess() {
        when(userRepository.existsByEmail(registrationRequest.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(registrationRequest.getPassword())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        UserRegistrationResponse response = userService.registerUser(registrationRequest);

        assertNotNull(response);
        assertEquals("test@example.com", response.getEmail());
        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals("CUSTOMER", response.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterUserWithDuplicateEmail() {
        when(userRepository.existsByEmail(registrationRequest.getEmail())).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> {
            userService.registerUser(registrationRequest);
        });
    }

    @Test
    void testRegisterUserWithEmptyEmail() {
        registrationRequest.setEmail("");

        assertThrows(InvalidInputException.class, () -> {
            userService.registerUser(registrationRequest);
        });
    }

    @Test
    void testRegisterUserWithEmptyPassword() {
        registrationRequest.setPassword("");

        assertThrows(InvalidInputException.class, () -> {
            userService.registerUser(registrationRequest);
        });
    }

    @Test
    void testGetUserByEmailSuccess() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        User result = userService.getUserByEmail("test@example.com");

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    void testGetUserByEmailNotFound() {
        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            userService.getUserByEmail("notfound@example.com");
        });
    }

    @Test
    void testValidatePasswordSuccess() {
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);

        boolean result = userService.validatePassword(testUser, "password123");

        assertTrue(result);
    }

    @Test
    void testValidatePasswordFailure() {
        when(passwordEncoder.matches("wrongPassword", "hashedPassword")).thenReturn(false);

        boolean result = userService.validatePassword(testUser, "wrongPassword");

        assertFalse(result);
    }
}
