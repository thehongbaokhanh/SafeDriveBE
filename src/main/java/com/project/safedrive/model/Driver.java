package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String phone;
    private String licenseNumber;

    private Boolean available;

    @OneToMany(mappedBy = "driver")
    private List<Booking> bookings;
}
