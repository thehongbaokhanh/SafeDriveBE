package com.project.safedrive.service;

import com.project.safedrive.model.Driver;

import java.util.List;

public interface DriverService {
    List<Driver> getAllDrivers();
    void acceptBooking(Long driverId, Long bookingId);
}
