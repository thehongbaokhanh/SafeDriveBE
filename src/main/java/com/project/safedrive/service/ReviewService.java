package com.project.safedrive.service;

import com.project.safedrive.model.Review;

import java.util.List;

public interface ReviewService {

    Review createReview(Long bookingId, Long userId, Integer rating, String comment);

    List<Review> getReviewsByDriver(Long driverId);

    List<Review> getReviewsByUser(Long userId);

    Review getReviewByBookingId(Long bookingId);

    Double getDriverAverageRating(Long driverId);

    Review updateReview(Long reviewId, Integer rating, String comment);

    void deleteReview(Long reviewId, Long userId);
}