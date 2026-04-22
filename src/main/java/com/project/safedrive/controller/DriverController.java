package com.project.safedrive.controller;

import com.project.safedrive.model.Booking;
import com.project.safedrive.model.Driver;
import com.project.safedrive.model.Vehicle;
import com.project.safedrive.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class DriverController {

    private final DriverService driverService;

    @GetMapping
    public ResponseEntity<?> getAllDrivers() {
        try {
            List<Driver> drivers = driverService.getAllDrivers();
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", drivers,
                    "total", drivers.size()
            ));
        } catch (Exception e) {
            log.error("Failed to fetch drivers: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableDrivers() {
        try {
            List<Driver> drivers = driverService.getAvailableDrivers();
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", drivers,
                    "total", drivers.size()
            ));
        } catch (Exception e) {
            log.error("Failed to fetch available drivers: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerDriver(
            @RequestParam Long userId,
            @Valid @RequestBody DriverRegistrationRequest request) {
        try {
            Driver driver = driverService.registerDriver(
                    userId,
                    request.getDriverInfo(),
                    request.getVehicleInfo()
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "success", true,
                            "message", "Driver registered successfully",
                            "data", driver
                    ));
        } catch (Exception e) {
            log.error("Failed to register driver: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{driverId}/accept-booking/{bookingId}")
    public ResponseEntity<?> acceptBooking(
            @PathVariable Long driverId,
            @PathVariable Long bookingId) {
        try {
            Booking booking = driverService.acceptBooking(driverId, bookingId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Booking accepted successfully",
                    "data", booking
            ));
        } catch (Exception e) {
            log.error("Failed to accept booking: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{driverId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long driverId,
            @RequestParam Driver.DriverStatus status) {
        try {
            Driver driver = driverService.updateDriverStatus(driverId, status);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Driver status updated",
                    "data", driver
            ));
        } catch (Exception e) {
            log.error("Failed to update driver status: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}

// Helper class for driver registration
class DriverRegistrationRequest {
    private Driver driverInfo;
    private Vehicle vehicleInfo;

    // Getters and setters
    public Driver getDriverInfo() { return driverInfo; }
    public void setDriverInfo(Driver driverInfo) { this.driverInfo = driverInfo; }
    public Vehicle getVehicleInfo() { return vehicleInfo; }
    public void setVehicleInfo(Vehicle vehicleInfo) { this.vehicleInfo = vehicleInfo; }
}