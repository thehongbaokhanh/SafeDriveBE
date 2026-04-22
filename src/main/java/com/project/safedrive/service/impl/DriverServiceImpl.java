package com.project.safedrive.service.impl;

import com.project.safedrive.model.Booking;
import com.project.safedrive.model.Driver;
import com.project.safedrive.model.User;
import com.project.safedrive.model.Vehicle;
import com.project.safedrive.repository.user.BookingRepository;
import com.project.safedrive.repository.user.DriverRepository;
import com.project.safedrive.repository.user.UserRepository;
import com.project.safedrive.repository.user.VehicleRepository;
import com.project.safedrive.service.DriverService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    public List<Driver> getAllDrivers() {
        log.info("📋 Fetching all drivers");
        return driverRepository.findAll();
    }

    @Override
    public List<Driver> getAvailableDrivers() {
        log.info("📋 Fetching available drivers");
        return driverRepository.findByStatusAndVerified(Driver.DriverStatus.ONLINE, true);
    }

    @Override
    public Driver getDriverById(Long id) {
        log.info("🔍 Fetching driver with ID: {}", id);
        return driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found with ID: " + id));
    }

    @Override
    public Driver registerDriver(Long userId, Driver driverInfo, Vehicle vehicleInfo) {
        log.info("📝 Registering new driver for user ID: {}", userId);

        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Check if user is already a driver
        if (driverRepository.findByUserId(userId).isPresent()) {
            throw new RuntimeException("User is already registered as a driver");
        }

        // Create driver profile
        Driver driver = new Driver();
        driver.setUser(user);
        driver.setLicenseNumber(driverInfo.getLicenseNumber());
        driver.setLicensePlateNumber(driverInfo.getLicensePlateNumber());
        driver.setVehicleModel(vehicleInfo.getModel());
        driver.setVehicleColor(vehicleInfo.getColor());
        driver.setStatus(Driver.DriverStatus.OFFLINE);
        driver.setVerified(false);
        driver.setAverageRating(0.0);
        driver.setTotalTrips(0);

        Driver savedDriver = driverRepository.save(driver);

        // Create vehicle
        Vehicle vehicle = new Vehicle();
        vehicle.setBrand(vehicleInfo.getBrand());
        vehicle.setModel(vehicleInfo.getModel());
        vehicle.setYear(vehicleInfo.getYear());
        vehicle.setPlateNumber(vehicleInfo.getPlateNumber());
        vehicle.setColor(vehicleInfo.getColor());
        vehicle.setType(vehicleInfo.getType());
        vehicle.setCapacity(vehicleInfo.getCapacity());
        vehicle.setDriver(savedDriver);
        vehicle.setVerified(false);

        vehicleRepository.save(vehicle);

        // Update user role
        user.setRole(User.Role.DRIVER);
        userRepository.save(user);

        log.info("✅ Driver registered successfully with ID: {}", savedDriver.getId());
        return savedDriver;
    }

    @Override
    public Booking acceptBooking(Long driverId, Long bookingId) {
        log.info("🚗 Driver ID: {} accepting booking ID: {}", driverId, bookingId);

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found with ID: " + driverId));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        // Validate driver is available
        if (!driver.isAvailable()) {
            throw new RuntimeException("Driver is not available");
        }

        // Validate booking is pending
        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new RuntimeException("Booking is no longer available");
        }

        // Assign driver to booking
        booking.setDriver(driver);
        booking.setStatus(Booking.BookingStatus.ACCEPTED);

        // Update driver status
        driver.setStatus(Driver.DriverStatus.BUSY);
        driverRepository.save(driver);

        Booking updatedBooking = bookingRepository.save(booking);
        log.info("✅ Booking accepted successfully");

        return updatedBooking;
    }

    @Override
    public Driver updateDriverStatus(Long driverId, Driver.DriverStatus status) {
        log.info("🔄 Updating driver ID: {} status to: {}", driverId, status);

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found with ID: " + driverId));

        driver.setStatus(status);

        // If driver is offline or busy, update current location if provided
        if (status == Driver.DriverStatus.ONLINE) {
            log.info("✅ Driver is now online and available");
        }

        Driver updatedDriver = driverRepository.save(driver);
        log.info("✅ Driver status updated successfully");

        return updatedDriver;
    }

    @Override
    public Driver updateDriverLocation(Long driverId, Double latitude, Double longitude) {
        log.info("📍 Updating driver ID: {} location to: {}, {}", driverId, latitude, longitude);

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found with ID: " + driverId));

        driver.setCurrentLatitude(latitude);
        driver.setCurrentLongitude(longitude);

        return driverRepository.save(driver);
    }

    @Override
    public Driver completeTrip(Long driverId, Long bookingId) {
        log.info("🏁 Driver ID: {} completing trip for booking ID: {}", driverId, bookingId);

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found with ID: " + driverId));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + bookingId));

        // Validate driver owns this booking
        if (!booking.getDriver().getId().equals(driverId)) {
            throw new RuntimeException("This booking belongs to another driver");
        }

        // Update booking status
        booking.setStatus(Booking.BookingStatus.COMPLETED);
        booking.setEndTime(java.time.LocalDateTime.now());
        bookingRepository.save(booking);

        // Update driver status and stats
        driver.setStatus(Driver.DriverStatus.ONLINE);
        driver.setTotalTrips(driver.getTotalTrips() + 1);

        Driver updatedDriver = driverRepository.save(driver);
        log.info("✅ Trip completed successfully");

        return updatedDriver;
    }

    @Override
    public List<Booking> getDriverBookings(Long driverId) {
        log.info("📋 Fetching bookings for driver ID: {}", driverId);
        return bookingRepository.findByDriverId(driverId);
    }
}