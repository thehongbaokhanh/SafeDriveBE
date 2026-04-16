package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String brand;
    private String plateNumber;

    @OneToOne
    @JoinColumn(name = "driver_id")
    private Driver driver;
}
