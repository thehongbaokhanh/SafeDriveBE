package com.project.safedrive.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    // Chỉ sửa dòng amount
    @Column(nullable = false, columnDefinition = "DECIMAL(10,2)")
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method = PaymentMethod.CASH;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    private String transactionId; // Mã giao dịch từ cổng thanh toán

    private String paymentUrl; // URL thanh toán (MOMO/VNPAY)

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime paidAt;

    public enum PaymentMethod {
        CASH, MOMO, VNPAY, ZALOPAY
    }

    public enum PaymentStatus {
        PENDING, PROCESSING, COMPLETED, FAILED, REFUNDED
    }

    // Helper methods
    public boolean isPaid() {
        return this.status == PaymentStatus.COMPLETED;
    }

    public boolean isOnlinePayment() {
        return this.method != PaymentMethod.CASH;
    }
}