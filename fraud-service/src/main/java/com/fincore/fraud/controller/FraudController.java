package com.fincore.fraud.controller;

import com.fincore.fraud.dto.FraudCheckRequest;
import com.fincore.fraud.dto.FraudCheckResponse;
import com.fincore.fraud.service.FraudDetectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fraud")
@Tag(name = "Fraud Detection", description = "Transaction fraud evaluation and flagged transaction review")
public class FraudController {

    private final FraudDetectionService fraudService;

    public FraudController(FraudDetectionService fraudService) {
        this.fraudService = fraudService;
    }

    @PostMapping("/evaluate")
    @Operation(summary = "Evaluate a payment request against fraud detection rules")
    public ResponseEntity<FraudCheckResponse> evaluate(@Valid @RequestBody FraudCheckRequest request) {
        return ResponseEntity.ok(fraudService.evaluate(request));
    }

    @GetMapping("/flagged")
    @Operation(summary = "List all flagged (REVIEW or REJECTED) fraud records")
    public ResponseEntity<List<FraudCheckResponse>> getFlagged() {
        return ResponseEntity.ok(fraudService.getFlaggedRecords());
    }

    @GetMapping("/flagged/me")
    @Operation(summary = "List flagged fraud records for the authenticated user")
    public ResponseEntity<List<FraudCheckResponse>> getMyFlagged(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(fraudService.getFlaggedRecordsForUser(userId));
    }

    @GetMapping("/records")
    @Operation(summary = "List all fraud evaluation records")
    public ResponseEntity<List<FraudCheckResponse>> getAllRecords() {
        return ResponseEntity.ok(fraudService.getAllRecords());
    }
}