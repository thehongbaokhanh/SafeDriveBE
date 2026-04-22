package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;

    @Column(nullable = false)
    private String fullName;

    private String passwordHash;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(unique = true)
    private String phone;

    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.CUSTOMER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ACTIVE;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Quan hệ 1-1 với Driver (nếu user đăng ký làm tài xế)
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private Driver driverProfile;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Booking> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Review> reviews = new ArrayList<>();

    public enum Role {
        CUSTOMER, DRIVER, ADMIN
    }

    public enum Status {
        ACTIVE, INACTIVE, BANNED, PENDING_VERIFICATION
    }

    // Helper methods
    public boolean isDriver() {
        return this.role == Role.DRIVER && this.driverProfile != null;
    }

    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }
}