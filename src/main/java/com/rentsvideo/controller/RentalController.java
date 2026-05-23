package com.rentsvideo.controller;

import com.rentsvideo.dto.RentalResponse;
import com.rentsvideo.service.RentalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @PostMapping("/videos/{videoId}/rent")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<RentalResponse> rentVideo(@PathVariable Long videoId, Authentication authentication) {
        String userEmail = authentication.getName();
        RentalResponse response = rentalService.rentVideo(userEmail, videoId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/videos/{videoId}/return")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<RentalResponse> returnVideo(@PathVariable Long videoId, Authentication authentication) {
        String userEmail = authentication.getName();
        RentalResponse response = rentalService.returnVideo(userEmail, videoId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/me/rentals")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<List<RentalResponse>> getMyActiveRentals(Authentication authentication) {
        String userEmail = authentication.getName();
        List<RentalResponse> rentals = rentalService.getUserRentals(userEmail);
        return ResponseEntity.ok(rentals);
    }
}
