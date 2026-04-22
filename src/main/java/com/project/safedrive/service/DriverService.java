package com.project.safedrive.service;

import com.project.safedrive.model.Booking;
import com.project.safedrive.model.Driver;
import com.project.safedrive.model.Vehicle;

import java.util.List;

public interface DriverService {

    List<Driver> getAllDrivers();

    List<Driver> getAvailableDrivers();

    Driver getDriverById(Long id);

    Driver registerDriver(Long userId, Driver driverInfo, Vehicle vehicleInfo);

    Booking acceptBooking(Long driverId, Long bookingId);

    Driver updateDriverStatus(Long driverId, Driver.DriverStatus status);

    Driver updateDriverLocation(Long driverId, Double latitude, Double longitude);

    Driver completeTrip(Long driverId, Long bookingId);

    List<Booking> getDriverBookings(Long driverId);
}