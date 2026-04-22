package com.project.safedrive.repository.user;

import com.project.safedrive.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByDriverId(Long driverId);
    List<Booking> findByStatus(Booking.BookingStatus status);
}