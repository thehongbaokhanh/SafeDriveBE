package com.project.safedrive.service.impl;

import com.project.safedrive.model.Booking;
import com.project.safedrive.model.Driver;
import com.project.safedrive.model.Review;
import com.project.safedrive.model.User;
import com.project.safedrive.repository.user.BookingRepository;
import com.project.safedrive.repository.user.DriverRepository;
import com.project.safedrive.repository.user.ReviewRepository;
import com.project.safedrive.repository.user.UserRepository;
import com.project.safedrive.service.ReviewService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;

    @Override
    public Review createReview(Long bookingId, Long userId, Integer rating, String comment) {
        log.info("⭐ Creating review for booking ID: {} by user ID: {}", bookingId, userId);

        // Validate booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Validate user owns this booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only review your own bookings");
        }

        // Validate booking is completed
        if (booking.getStatus() != Booking.BookingStatus.COMPLETED) {
            throw new RuntimeException("You can only review completed bookings");
        }

        // Check if review already exists
        if (booking.getReview() != null) {
            throw new RuntimeException("This booking has already been reviewed");
        }

        // Validate driver exists
        if (booking.getDriver() == null) {
            throw new RuntimeException("No driver assigned to this booking");
        }

        // Validate rating
        if (rating < 1 || rating > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        // Create review
        Review review = new Review();
        review.setBooking(booking);
        review.setUser(user);
        review.setDriver(booking.getDriver());
        review.setRating(rating);
        review.setComment(comment);

        Review savedReview = reviewRepository.save(review);

        // Update driver's average rating
        updateDriverRating(booking.getDriver().getId());

        log.info("✅ Review created successfully with ID: {}", savedReview.getId());
        return savedReview;
    }

    @Override
    public List<Review> getReviewsByDriver(Long driverId) {
        log.info("📋 Fetching reviews for driver ID: {}", driverId);
        return reviewRepository.findByDriverId(driverId);
    }

    @Override
    public List<Review> getReviewsByUser(Long userId) {
        log.info("📋 Fetching reviews by user ID: {}", userId);
        return reviewRepository.findByUserId(userId);
    }

    @Override
    public Review getReviewByBookingId(Long bookingId) {
        log.info("🔍 Fetching review for booking ID: {}", bookingId);
        return reviewRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Review not found for booking ID: " + bookingId));
    }

    @Override
    public Double getDriverAverageRating(Long driverId) {
        log.info("📊 Calculating average rating for driver ID: {}", driverId);

        List<Review> reviews = reviewRepository.findByDriverId(driverId);

        if (reviews.isEmpty()) {
            return 0.0;
        }

        double average = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        // Round to 2 decimal places
        return Math.round(average * 100.0) / 100.0;
    }

    @Override
    public Review updateReview(Long reviewId, Integer rating, String comment) {
        log.info("✏️ Updating review ID: {}", reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found with ID: " + reviewId));

        if (rating != null) {
            if (rating < 1 || rating > 5) {
                throw new RuntimeException("Rating must be between 1 and 5");
            }
            review.setRating(rating);
        }

        if (comment != null) {
            review.setComment(comment);
        }

        Review updatedReview = reviewRepository.save(review);

        // Update driver's average rating
        updateDriverRating(review.getDriver().getId());

        log.info("✅ Review updated successfully");
        return updatedReview;
    }

    @Override
    public void deleteReview(Long reviewId, Long userId) {
        log.info("🗑️ Deleting review ID: {} by user ID: {}", reviewId, userId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found with ID: " + reviewId));

        // Check if user owns this review or is admin
        if (!review.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to delete this review");
        }

        Long driverId = review.getDriver().getId();

        reviewRepository.delete(review);

        // Update driver's average rating
        updateDriverRating(driverId);

        log.info("✅ Review deleted successfully");
    }

    // Helper method to update driver's average rating
    private void updateDriverRating(Long driverId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found with ID: " + driverId));

        Double averageRating = getDriverAverageRating(driverId);
        driver.setAverageRating(averageRating);
        driverRepository.save(driver);

        log.info("📊 Updated driver ID: {} average rating to: {}", driverId, averageRating);
    }
}