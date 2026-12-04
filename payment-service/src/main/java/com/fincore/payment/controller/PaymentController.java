package com.fincore.payment.controller;

import com.fincore.payment.dto.PaymentResponse;
import com.fincore.payment.dto.PaymentStatsResponse;
import com.fincore.payment.dto.PaymentTransferRequest;
import com.fincore.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Money transfer, payment history, and statistics endpoints")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer money between two bank accounts with idempotency protection")
    public ResponseEntity<PaymentResponse> transfer(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PaymentTransferRequest request) {
        PaymentResponse response = paymentService.processTransfer(userId, idempotencyKey, request);
        HttpStatus status = response.duplicateRequest() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/me")
    @Operation(summary = "Get payment history for the authenticated customer")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(paymentService.getMyPayments(userId));
    }

    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "Get payment history for a specific account number")
    public ResponseEntity<List<PaymentResponse>> getByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(paymentService.getPaymentsByAccount(accountNumber));
    }

    @GetMapping("/{transactionReference}")
    @Operation(summary = "Get payment details by transaction reference")
    public ResponseEntity<PaymentResponse> getByReference(@PathVariable String transactionReference) {
        return ResponseEntity.ok(paymentService.getPaymentByReference(transactionReference));
    }

    @GetMapping
    @Operation(summary = "List all payments (Admin)")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/stats")
    @Operation(summary = "Get aggregate payment statistics (Admin)")
    public ResponseEntity<PaymentStatsResponse> getStats() {
        return ResponseEntity.ok(paymentService.getPaymentStats());
    }
}