package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String pickupLocation;

    @Column(columnDefinition = "DECIMAL(10,6)")
    private Double pickupLatitude;

    @Column(columnDefinition = "DECIMAL(10,6)")
    private Double pickupLongitude;

    @Column(nullable = false)
    private String dropoffLocation;

    @Column(columnDefinition = "DECIMAL(10,6)")
    private Double dropoffLatitude;

    @Column(columnDefinition = "DECIMAL(10,6)")
    private Double dropoffLongitude;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Column(columnDefinition = "DECIMAL(10,2)")
    private Double estimatedPrice;

    @Column(columnDefinition = "DECIMAL(10,2)")
    private Double finalPrice;

    private Double distanceInKm;
    private Integer estimatedDurationInMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    private String cancellationReason;
    private LocalDateTime cancelledAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private Driver driver;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Payment payment;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL)
    private Review review;

    public enum BookingStatus {
        PENDING, ACCEPTED, DRIVER_ARRIVED, IN_PROGRESS, COMPLETED, CANCELLED, NO_DRIVER_FOUND
    }

    public boolean canBeCancelled() {
        return this.status == BookingStatus.PENDING || this.status == BookingStatus.ACCEPTED;
    }

    public boolean isCompleted() {
        return this.status == BookingStatus.COMPLETED;
    }
}