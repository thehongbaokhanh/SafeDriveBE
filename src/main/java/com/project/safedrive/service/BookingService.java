package com.project.safedrive.service;

import com.project.safedrive.model.Booking;

import java.util.List;

public interface BookingService {
    Booking createBooking(Booking booking);
    List<Booking> getAll();
    void cancelBooking(Long id);
}
