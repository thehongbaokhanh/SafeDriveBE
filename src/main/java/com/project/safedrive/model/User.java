package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String email;
    private String phone;

    private String role; // USER / DRIVER / ADMIN

    @OneToMany(mappedBy = "user")
    private List<Booking> bookings;
}