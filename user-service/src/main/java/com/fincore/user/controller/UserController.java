package com.fincore.user.controller;

import com.fincore.user.dto.AssociateAccountRequest;
import com.fincore.user.dto.CreateProfileRequest;
import com.fincore.user.dto.CustomerProfileResponse;
import com.fincore.user.dto.UpdateProfileRequest;
import com.fincore.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Customer profile and account association endpoints")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Create a customer profile")
    public ResponseEntity<CustomerProfileResponse> createProfile(@Valid @RequestBody CreateProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createProfile(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Get logged-in customer's profile")
    public ResponseEntity<CustomerProfileResponse> getMyProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(userService.getProfileByUserId(userId));
    }

    @PutMapping("/me")
    @Operation(summary = "Update logged-in customer's profile")
    public ResponseEntity<CustomerProfileResponse> updateMyProfile(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(userId, request));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Retrieve customer profile by userId")
    public ResponseEntity<CustomerProfileResponse> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getProfileByUserId(userId));
    }

    @PostMapping("/{userId}/accounts")
    @Operation(summary = "Associate a bank account number with a customer profile")
    public ResponseEntity<CustomerProfileResponse> associateAccount(
            @PathVariable Long userId,
            @Valid @RequestBody AssociateAccountRequest request) {
        return ResponseEntity.ok(userService.associateAccount(userId, request.accountNumber()));
    }

    @GetMapping
    @Operation(summary = "List all customer profiles")
    public ResponseEntity<List<CustomerProfileResponse>> getAllCustomers() {
        return ResponseEntity.ok(userService.getAllCustomers());
    }
}