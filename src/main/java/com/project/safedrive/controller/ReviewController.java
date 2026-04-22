package com.project.safedrive.controller;

import com.project.safedrive.model.Review;
import com.project.safedrive.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<?> createReview(@Valid @RequestBody CreateReviewRequest request) {
        try {
            Long userId = getCurrentUserId();
            log.info("⭐ Creating review for booking ID: {} by user ID: {}", request.getBookingId(), userId);

            Review review = reviewService.createReview(
                    request.getBookingId(),
                    userId,
                    request.getRating(),
                    request.getComment()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Review created successfully");
            response.put("data", review);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("❌ Failed to create review: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<?> getReviewsByDriver(@PathVariable Long driverId) {
        try {
            log.info("📋 Fetching reviews for driver ID: {}", driverId);

            List<Review> reviews = reviewService.getReviewsByDriver(driverId);
            Double averageRating = reviewService.getDriverAverageRating(driverId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", reviews);
            response.put("total", reviews.size());
            response.put("averageRating", averageRating);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch driver reviews: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<?> getMyReviews() {
        try {
            Long userId = getCurrentUserId();
            log.info("📋 Fetching reviews by user ID: {}", userId);

            List<Review> reviews = reviewService.getReviewsByUser(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", reviews);
            response.put("total", reviews.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch user reviews: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getReviewByBookingId(@PathVariable Long bookingId) {
        try {
            log.info("🔍 Fetching review for booking ID: {}", bookingId);

            Review review = reviewService.getReviewByBookingId(bookingId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", review);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch review: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<?> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody UpdateReviewRequest request) {
        try {
            log.info("✏️ Updating review ID: {}", reviewId);

            Review review = reviewService.updateReview(
                    reviewId,
                    request.getRating(),
                    request.getComment()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Review updated successfully");
            response.put("data", review);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to update review: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<?> deleteReview(@PathVariable Long reviewId) {
        try {
            Long userId = getCurrentUserId();
            log.info("🗑️ Deleting review ID: {} by user ID: {}", reviewId, userId);

            reviewService.deleteReview(reviewId, userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Review deleted successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to delete review: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/driver/{driverId}/rating")
    public ResponseEntity<?> getDriverAverageRating(@PathVariable Long driverId) {
        try {
            log.info("📊 Fetching average rating for driver ID: {}", driverId);

            Double averageRating = reviewService.getDriverAverageRating(driverId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("driverId", driverId);
            response.put("averageRating", averageRating);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch driver rating: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/driver/{driverId}/stats")
    public ResponseEntity<?> getDriverReviewStats(@PathVariable Long driverId) {
        try {
            log.info("📊 Fetching review stats for driver ID: {}", driverId);

            List<Review> reviews = reviewService.getReviewsByDriver(driverId);
            Double averageRating = reviewService.getDriverAverageRating(driverId);

            // Tính toán thống kê
            Map<Integer, Long> ratingDistribution = new HashMap<>();
            for (int i = 1; i <= 5; i++) {
                final int rating = i;
                long count = reviews.stream()
                        .filter(r -> r.getRating() == rating)
                        .count();
                ratingDistribution.put(rating, count);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("driverId", driverId);
            response.put("totalReviews", reviews.size());
            response.put("averageRating", averageRating);
            response.put("ratingDistribution", ratingDistribution);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch driver review stats: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // Helper method to get current user ID from security context
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof com.project.safedrive.model.CustomUserDetails) {
                return ((com.project.safedrive.model.CustomUserDetails) principal).getUserId();
            } else if (principal instanceof org.springframework.security.core.userdetails.User) {
                String username = ((org.springframework.security.core.userdetails.User) principal).getUsername();
                log.warn("Using Spring Security User - consider using CustomUserDetails");
                return 1L; // Default test user ID
            }
        }

        throw new RuntimeException("User not authenticated");
    }
}

// Request DTOs
class CreateReviewRequest {
    private Long bookingId;
    private Integer rating;
    private String comment;

    // Getters and setters
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}

class UpdateReviewRequest {
    private Integer rating;
    private String comment;

    // Getters and setters
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}