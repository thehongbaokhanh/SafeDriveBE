package com.project.safedrive.service.impl;

import com.project.safedrive.model.Booking;
import com.project.safedrive.model.User;
import com.project.safedrive.model.Driver;
import com.project.safedrive.repository.user.BookingRepository;
import com.project.safedrive.repository.user.UserRepository;
import com.project.safedrive.repository.user.DriverRepository;
import com.project.safedrive.service.BookingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;

    @Override
    public Booking createBooking(Booking booking, Long userId) {
        log.info("📝 Creating new booking for user ID: {}", userId);

        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Validate required fields
        if (booking.getPickupLocation() == null || booking.getDropoffLocation() == null) {
            throw new RuntimeException("Pickup and dropoff locations are required");
        }

        // Set booking properties
        booking.setUser(user);
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());

        // Calculate estimated price (simple calculation)
        if (booking.getDistanceInKm() != null && booking.getDistanceInKm() > 0) {
            double estimatedPrice = calculateEstimatedPrice(booking.getDistanceInKm());
            booking.setEstimatedPrice(estimatedPrice);
        }

        Booking savedBooking = bookingRepository.save(booking);
        log.info("✅ Booking created successfully with ID: {}", savedBooking.getId());

        return savedBooking;
    }

    @Override
    public List<Booking> getAllBookings() {
        log.info("📋 Fetching all bookings");
        return bookingRepository.findAll();
    }

    @Override
    public List<Booking> getUserBookings(Long userId) {
        log.info("📋 Fetching bookings for user ID: {}", userId);
        return bookingRepository.findByUserId(userId);
    }

    @Override
    public List<Booking> getDriverBookings(Long driverId) {
        log.info("📋 Fetching bookings for driver ID: {}", driverId);
        return bookingRepository.findByDriverId(driverId);
    }

    @Override
    public Booking getBookingById(Long id) {
        log.info("🔍 Fetching booking with ID: {}", id);
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));
    }

    @Override
    public Booking cancelBooking(Long id, Long userId) {
        log.info("❌ Cancelling booking ID: {} by user ID: {}", id, userId);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));

        // Check if user owns this booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to cancel this booking");
        }

        // Check if booking can be cancelled
        if (!booking.canBeCancelled()) {
            throw new RuntimeException("Booking cannot be cancelled at this stage");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());

        Booking cancelledBooking = bookingRepository.save(booking);
        log.info("✅ Booking cancelled successfully");

        return cancelledBooking;
    }

    @Override
    public Booking updateBookingStatus(Long id, Booking.BookingStatus status) {
        log.info("🔄 Updating booking ID: {} to status: {}", id, status);

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));

        booking.setStatus(status);

        if (status == Booking.BookingStatus.COMPLETED) {
            booking.setEndTime(LocalDateTime.now());
        } else if (status == Booking.BookingStatus.IN_PROGRESS) {
            booking.setStartTime(LocalDateTime.now());
        }

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("✅ Booking status updated successfully");

        return updatedBooking;
    }

    @Override
    public Booking assignDriver(Long bookingId, Long driverId) {
        log.info("🚗 Assigning driver ID: {} to booking ID: {}", driverId, bookingId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found with ID: " + driverId));

        // Check if driver is available
        if (!driver.isAvailable()) {
            throw new RuntimeException("Driver is not available");
        }

        booking.setDriver(driver);
        booking.setStatus(Booking.BookingStatus.ACCEPTED);

        // Update driver status
        driver.setStatus(Driver.DriverStatus.BUSY);
        driverRepository.save(driver);

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("✅ Driver assigned successfully");

        return updatedBooking;
    }

    @Override
    public List<Booking> getAvailableBookings() {
        log.info("📋 Fetching available bookings");
        return bookingRepository.findByStatus(Booking.BookingStatus.PENDING);
    }

    // Helper method to calculate estimated price
    private double calculateEstimatedPrice(double distanceInKm) {
        double basePrice = 15000; // 15,000 VND base price
        double pricePerKm = 8000;  // 8,000 VND per km

        return basePrice + (distanceInKm * pricePerKm);
    }
}