package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "drivers")
@Data
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, unique = true)
    private String licenseNumber;

    @Column(nullable = false)
    private String licensePlateNumber;

    private String vehicleModel;
    private String vehicleColor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DriverStatus status = DriverStatus.OFFLINE;

    private Boolean verified = false;

    @Column(columnDefinition = "DECIMAL(3,2)")
    private Double averageRating = 0.0;

    private Integer totalTrips = 0;
    private Double currentLatitude;
    private Double currentLongitude;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "driver", cascade = CascadeType.ALL)
    private Vehicle vehicle;

    @OneToMany(mappedBy = "driver")
    private List<Booking> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "driver")
    private List<Review> reviews = new ArrayList<>();

    public enum DriverStatus {
        ONLINE, OFFLINE, BUSY, ON_TRIP
    }

    public String getDriverName() {
        return user != null ? user.getFullName() : "Unknown";
    }

    public String getPhoneNumber() {
        return user != null ? user.getPhone() : null;
    }

    public boolean isAvailable() {
        return this.status == DriverStatus.ONLINE && this.verified;
    }
}