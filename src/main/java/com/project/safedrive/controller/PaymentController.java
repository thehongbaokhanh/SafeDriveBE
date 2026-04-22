package com.project.safedrive.controller;

import com.project.safedrive.model.Payment;
import com.project.safedrive.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(
            @RequestParam Long bookingId,
            @RequestParam Payment.PaymentMethod method) {
        try {
            log.info("💳 Processing payment for booking ID: {} with method: {}", bookingId, method);

            Payment payment = paymentService.processPayment(bookingId, method);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment processed successfully");
            response.put("data", payment);

            // Nếu là thanh toán online, trả về URL thanh toán
            if (payment.isOnlinePayment() && payment.getPaymentUrl() != null) {
                response.put("paymentUrl", payment.getPaymentUrl());
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("❌ Failed to process payment: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/confirm")
    public ResponseEntity<?> confirmPayment(
            @RequestParam Long paymentId,
            @RequestParam String transactionId) {
        try {
            log.info("✅ Confirming payment ID: {} with transaction: {}", paymentId, transactionId);

            Payment payment = paymentService.confirmPayment(paymentId, transactionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment confirmed successfully");
            response.put("data", payment);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to confirm payment: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getPaymentByBookingId(@PathVariable Long bookingId) {
        try {
            log.info("🔍 Fetching payment for booking ID: {}", bookingId);

            Payment payment = paymentService.getPaymentByBookingId(bookingId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", payment);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch payment: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<?> refundPayment(@PathVariable Long paymentId) {
        try {
            log.info("💰 Processing refund for payment ID: {}", paymentId);

            Payment payment = paymentService.refundPayment(paymentId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment refunded successfully");
            response.put("data", payment);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to refund payment: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/{paymentId}/fail")
    public ResponseEntity<?> failPayment(
            @PathVariable Long paymentId,
            @RequestParam(required = false, defaultValue = "Payment failed") String reason) {
        try {
            log.info("❌ Marking payment ID: {} as failed. Reason: {}", paymentId, reason);

            Payment payment = paymentService.failPayment(paymentId, reason);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment marked as failed");
            response.put("data", payment);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to mark payment as failed: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // Webhook endpoints cho payment gateways
    @PostMapping("/webhook/momo")
    public ResponseEntity<?> momoWebhook(@RequestBody Map<String, Object> payload) {
        try {
            log.info("📨 Received MOMO webhook: {}", payload);

            // Xử lý callback từ MOMO
            // Lấy thông tin từ payload và cập nhật payment status
            String orderId = (String) payload.get("orderId");
            String resultCode = (String) payload.get("resultCode");

            if ("0".equals(resultCode)) {
                // Thanh toán thành công
                // Tìm payment bằng orderId và confirm
                log.info("✅ MOMO payment successful for order: {}", orderId);
            } else {
                log.warn("⚠️ MOMO payment failed for order: {}", orderId);
            }

            return ResponseEntity.ok(Map.of("code", 0, "message", "Success"));

        } catch (Exception e) {
            log.error("❌ Error processing MOMO webhook: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("code", -1, "message", e.getMessage()));
        }
    }

    @PostMapping("/webhook/vnpay")
    public ResponseEntity<?> vnpayWebhook(@RequestBody Map<String, Object> payload) {
        try {
            log.info("📨 Received VNPAY webhook: {}", payload);

            // Xử lý callback từ VNPAY
            String vnp_ResponseCode = (String) payload.get("vnp_ResponseCode");
            String vnp_TxnRef = (String) payload.get("vnp_TxnRef");

            if ("00".equals(vnp_ResponseCode)) {
                // Thanh toán thành công
                log.info("✅ VNPAY payment successful for transaction: {}", vnp_TxnRef);
            } else {
                log.warn("⚠️ VNPAY payment failed for transaction: {}", vnp_TxnRef);
            }

            return ResponseEntity.ok(Map.of("RspCode", "00", "Message", "Confirm Success"));

        } catch (Exception e) {
            log.error("❌ Error processing VNPAY webhook: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("RspCode", "99", "Message", "Unknown error"));
        }
    }

    // Endpoint để lấy thông tin thanh toán cho client
    @GetMapping("/methods")
    public ResponseEntity<?> getPaymentMethods() {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Payment.PaymentMethod.values());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Failed to fetch payment methods: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}