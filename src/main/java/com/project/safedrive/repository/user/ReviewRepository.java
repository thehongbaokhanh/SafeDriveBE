package com.project.safedrive.repository.user;

import com.project.safedrive.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByDriverId(Long driverId);
    List<Review> findByUserId(Long userId);
    Optional<Review> findByBookingId(Long bookingId);
}