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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final VideoRepository videoRepository;

    @Transactional
    public RentalResponse rentVideo(String userEmail, Long videoId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        if (rentalRepository.countByUserAndActive(user, true) >= 2) {
            throw new InvalidInputException("Users can have up to two active rentals");
        }

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));

        if (!Boolean.TRUE.equals(video.getAvailabilityStatus())) {
            throw new InvalidInputException("Video is not available for rent");
        }

        video.setAvailabilityStatus(false);
        videoRepository.save(video);

        Rental rental = new Rental();
        rental.setUser(user);
        rental.setVideo(video);
        rental.setActive(true);
        Rental savedRental = rentalRepository.save(rental);

        return convertToResponse(savedRental);
    }

    @Transactional
    public RentalResponse returnVideo(String userEmail, Long videoId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));

        Rental rental = rentalRepository.findByUserAndVideoAndActive(user, video, true)
                .orElseThrow(() -> new InvalidInputException("No active rental found for this user and video"));

        rental.setActive(false);
        rental.setReturnedAt(System.currentTimeMillis());
        video.setAvailabilityStatus(true);

        videoRepository.save(video);
        Rental savedRental = rentalRepository.save(rental);

        return convertToResponse(savedRental);
    }

    public List<RentalResponse> getUserRentals(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        return rentalRepository.findByUserAndActive(user, true)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private RentalResponse convertToResponse(Rental rental) {
        Video video = rental.getVideo();
        return new RentalResponse(
                rental.getId(),
                video.getId(),
                video.getTitle(),
                video.getDirector(),
                video.getGenre(),
                rental.getActive(),
                rental.getRentedAt(),
                rental.getReturnedAt()
        );
    }
}
