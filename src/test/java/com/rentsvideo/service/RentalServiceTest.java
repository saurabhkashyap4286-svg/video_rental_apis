package com.rentsvideo.service;

import com.rentsvideo.dto.RentalResponse;
import com.rentsvideo.entity.Rental;
import com.rentsvideo.entity.User;
import com.rentsvideo.entity.Video;
import com.rentsvideo.exception.InvalidInputException;
import com.rentsvideo.exception.ResourceNotFoundException;
import com.rentsvideo.repository.RentalRepository;
import com.rentsvideo.repository.UserRepository;
import com.rentsvideo.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private RentalService rentalService;

    private User user;
    private Video video;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRole(User.Role.CUSTOMER);

        video = new Video();
        video.setId(1L);
        video.setTitle("The Matrix");
        video.setDirector("Lana Wachowski");
        video.setGenre("Sci-Fi");
        video.setAvailabilityStatus(true);
    }

    @Test
    void testRentVideoSuccess() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(rentalRepository.countByUserAndActive(user, true)).thenReturn(0);
        when(videoRepository.findById(video.getId())).thenReturn(Optional.of(video));
        when(videoRepository.save(any(Video.class))).thenReturn(video);
        when(rentalRepository.save(any(Rental.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RentalResponse response = rentalService.rentVideo(user.getEmail(), video.getId());

        assertNotNull(response);
        assertEquals(video.getId(), response.getVideoId());
        assertTrue(response.getActive());
        assertFalse(video.getAvailabilityStatus());
        verify(rentalRepository, times(1)).save(any(Rental.class));
    }

    @Test
    void testRentVideoWhenAlreadyHasTwoActiveRentals() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(rentalRepository.countByUserAndActive(user, true)).thenReturn(2);

        assertThrows(InvalidInputException.class, () -> rentalService.rentVideo(user.getEmail(), video.getId()));
    }

    @Test
    void testRentVideoWhenVideoNotAvailable() {
        video.setAvailabilityStatus(false);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(rentalRepository.countByUserAndActive(user, true)).thenReturn(0);
        when(videoRepository.findById(video.getId())).thenReturn(Optional.of(video));

        assertThrows(InvalidInputException.class, () -> rentalService.rentVideo(user.getEmail(), video.getId()));
    }

    @Test
    void testReturnVideoSuccess() {
        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(user);
        rental.setVideo(video);
        rental.setActive(true);
        rental.setRentedAt(System.currentTimeMillis());

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(videoRepository.findById(video.getId())).thenReturn(Optional.of(video));
        when(rentalRepository.findByUserAndVideoAndActive(user, video, true)).thenReturn(Optional.of(rental));
        when(videoRepository.save(any(Video.class))).thenReturn(video);
        when(rentalRepository.save(any(Rental.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RentalResponse response = rentalService.returnVideo(user.getEmail(), video.getId());

        assertNotNull(response);
        assertFalse(response.getActive());
        assertNotNull(response.getReturnedAt());
        assertTrue(video.getAvailabilityStatus());
        verify(rentalRepository, times(1)).save(any(Rental.class));
    }

    @Test
    void testReturnVideoWhenNoActiveRentalExists() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(videoRepository.findById(video.getId())).thenReturn(Optional.of(video));
        when(rentalRepository.findByUserAndVideoAndActive(user, video, true)).thenReturn(Optional.empty());

        assertThrows(InvalidInputException.class, () -> rentalService.returnVideo(user.getEmail(), video.getId()));
    }

    @Test
    void testGetUserRentalsSuccess() {
        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(user);
        rental.setVideo(video);
        rental.setActive(true);
        rental.setRentedAt(System.currentTimeMillis());

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(rentalRepository.findByUserAndActive(user, true)).thenReturn(Arrays.asList(rental));

        List<RentalResponse> rentals = rentalService.getUserRentals(user.getEmail());

        assertEquals(1, rentals.size());
        assertEquals(video.getId(), rentals.get(0).getVideoId());
    }
}
