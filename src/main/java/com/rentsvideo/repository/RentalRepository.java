package com.rentsvideo.repository;

import com.rentsvideo.entity.Rental;
import com.rentsvideo.entity.User;
import com.rentsvideo.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    int countByUserAndActive(User user, Boolean active);
    List<Rental> findByUserAndActive(User user, Boolean active);
    Optional<Rental> findByUserAndVideoAndActive(User user, Video video, Boolean active);
}
