package com.project.safedrive.controller;

import com.project.safedrive.model.Booking;
import com.project.safedrive.service.BookingService;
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
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody Booking booking) {
        try {
            log.info("📝 Creating new booking");

            // Lấy user ID từ authentication
            Long userId = getCurrentUserId();

            Booking createdBooking = bookingService.createBooking(booking, userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Booking created successfully");
            response.put("data", createdBooking);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("❌ Failed to create booking: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllBookings() {
        try {
            log.info("📋 Fetching all bookings");
            List<Booking> bookings = bookingService.getAllBookings();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", bookings);
            response.put("total", bookings.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch bookings: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id) {
        try {
            log.info("🔍 Fetching booking with ID: {}", id);
            Booking booking = bookingService.getBookingById(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", booking);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch booking: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<?> getMyBookings() {
        try {
            Long userId = getCurrentUserId();
            log.info("📋 Fetching bookings for user ID: {}", userId);

            List<Booking> bookings = bookingService.getUserBookings(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", bookings);
            response.put("total", bookings.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch user bookings: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableBookings() {
        try {
            log.info("📋 Fetching available bookings");
            List<Booking> bookings = bookingService.getAvailableBookings();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", bookings);
            response.put("total", bookings.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch available bookings: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        try {
            Long userId = getCurrentUserId();
            log.info("❌ Cancelling booking ID: {} by user ID: {}", id, userId);

            Booking cancelledBooking = bookingService.cancelBooking(id, userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Booking cancelled successfully");
            response.put("data", cancelledBooking);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to cancel booking: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateBookingStatus(
            @PathVariable Long id,
            @RequestParam Booking.BookingStatus status) {
        try {
            log.info("🔄 Updating booking ID: {} to status: {}", id, status);

            Booking updatedBooking = bookingService.updateBookingStatus(id, status);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Booking status updated successfully");
            response.put("data", updatedBooking);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to update booking status: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{bookingId}/assign-driver/{driverId}")
    public ResponseEntity<?> assignDriver(
            @PathVariable Long bookingId,
            @PathVariable Long driverId) {
        try {
            log.info("🚗 Assigning driver ID: {} to booking ID: {}", driverId, bookingId);

            Booking updatedBooking = bookingService.assignDriver(bookingId, driverId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Driver assigned successfully");
            response.put("data", updatedBooking);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to assign driver: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/filter")
    public ResponseEntity<?> filterBookings(
            @RequestParam(required = false) Booking.BookingStatus status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long driverId) {
        try {
            log.info("🔍 Filtering bookings - status: {}, userId: {}, driverId: {}",
                    status, userId, driverId);

            List<Booking> bookings;

            if (userId != null) {
                bookings = bookingService.getUserBookings(userId);
                if (status != null) {
                    bookings = bookings.stream()
                            .filter(b -> b.getStatus() == status)
                            .toList();
                }
            } else if (driverId != null) {
                bookings = bookingService.getDriverBookings(driverId);
                if (status != null) {
                    bookings = bookings.stream()
                            .filter(b -> b.getStatus() == status)
                            .toList();
                }
            } else if (status != null) {
                bookings = bookingService.getAllBookings().stream()
                        .filter(b -> b.getStatus() == status)
                        .toList();
            } else {
                bookings = bookingService.getAllBookings();
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", bookings);
            response.put("total", bookings.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to filter bookings: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        try {
            // Note: This is a soft delete (cancel) not hard delete
            Long userId = getCurrentUserId();
            log.info("🗑️ Deleting/Cancelling booking ID: {}", id);

            Booking cancelledBooking = bookingService.cancelBooking(id, userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Booking cancelled successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to delete booking: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // Helper method to get current user ID from security context
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            // This depends on your CustomUserDetails implementation
            Object principal = authentication.getPrincipal();

            if (principal instanceof com.project.safedrive.model.CustomUserDetails) {
                return ((com.project.safedrive.model.CustomUserDetails) principal).getUserId();
            } else if (principal instanceof org.springframework.security.core.userdetails.User) {
                // For testing purposes - you should fetch from database
                String username = ((org.springframework.security.core.userdetails.User) principal).getUsername();
                // You might want to inject UserRepository here to fetch the actual user ID
                log.warn("Using Spring Security User - consider using CustomUserDetails");
                return 1L; // Default test user ID
            }
        }

        throw new RuntimeException("User not authenticated");
    }
}