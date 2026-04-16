package com.project.safedrive.service.impl;

import com.project.safedrive.model.Booking;
import com.project.safedrive.model.Driver;
import com.project.safedrive.repository.user.BookingRepository;
import com.project.safedrive.repository.user.DriverRepository;
import com.project.safedrive.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverServiceImpl implements DriverService {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Override
    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    @Override
    public void acceptBooking(Long driverId, Long bookingId) {
        Driver driver = driverRepository.findById(driverId).get();
        Booking booking = bookingRepository.findById(bookingId).get();

        booking.setDriver(driver);
        booking.setStatus("ACCEPTED");

        bookingRepository.save(booking);
    }
}
