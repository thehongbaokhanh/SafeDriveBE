package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double amount;
    private String method; // CASH / MOMO / VNPAY
    private String status;

    @OneToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;
}
