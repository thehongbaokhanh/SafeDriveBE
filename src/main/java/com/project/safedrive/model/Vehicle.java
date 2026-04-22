package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
@Data
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false, unique = true)
    private String plateNumber;

    private String color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType type = VehicleType.STANDARD;

    private Integer capacity = 4;

    private String registrationCertificate; // URL ảnh đăng ký xe

    private String insuranceDocument; // URL ảnh bảo hiểm

    private Boolean verified = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToOne
    @JoinColumn(name = "driver_id", unique = true)
    private Driver driver;

    public enum VehicleType {
        STANDARD, PREMIUM, SUV, MINIVAN
    }

    // Helper methods
    public String getFullName() {
        return String.format("%s %s (%d)", brand, model, year);
    }
}