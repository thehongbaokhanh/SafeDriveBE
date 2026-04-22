package com.project.safedrive.service;

import com.project.safedrive.model.Booking;

import java.util.List;

public interface BookingService {

    Booking createBooking(Booking booking, Long userId);

    List<Booking> getAllBookings();

    List<Booking> getUserBookings(Long userId);

    List<Booking> getDriverBookings(Long driverId);

    Booking getBookingById(Long id);

    Booking cancelBooking(Long id, Long userId);

    Booking updateBookingStatus(Long id, Booking.BookingStatus status);

    Booking assignDriver(Long bookingId, Long driverId);

    List<Booking> getAvailableBookings();
}