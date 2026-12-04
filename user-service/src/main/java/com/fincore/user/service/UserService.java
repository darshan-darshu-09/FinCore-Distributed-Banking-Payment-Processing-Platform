package com.fincore.user.service;

import com.fincore.user.dto.CreateProfileRequest;
import com.fincore.user.dto.CustomerProfileResponse;
import com.fincore.user.dto.UpdateProfileRequest;
import com.fincore.user.entity.CustomerProfile;
import com.fincore.user.exception.ResourceNotFoundException;
import com.fincore.user.repository.CustomerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final CustomerProfileRepository repository;

    public UserService(CustomerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CustomerProfileResponse createProfile(CreateProfileRequest request) {
        return repository.findByUserId(request.userId())
                .map(this::toResponse)
                .orElseGet(() -> {
                    CustomerProfile profile = new CustomerProfile(
                            request.userId(),
                            request.fullName(),
                            request.email().trim().toLowerCase(),
                            request.phone(),
                            request.address()
                    );
                    return toResponse(repository.save(profile));
                });
    }

    public CustomerProfileResponse getProfileByUserId(Long userId) {
        CustomerProfile profile = repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for userId: " + userId));
        return toResponse(profile);
    }

    @Transactional
    public CustomerProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        CustomerProfile profile = repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for userId: " + userId));

        profile.setFullName(request.fullName().trim());
        profile.setPhone(request.phone());
        profile.setAddress(request.address());

        return toResponse(repository.save(profile));
    }

    @Transactional
    public CustomerProfileResponse associateAccount(Long userId, String accountNumber) {
        CustomerProfile profile = repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for userId: " + userId));

        if (!profile.getAccountNumbers().contains(accountNumber)) {
            profile.getAccountNumbers().add(accountNumber);
            repository.save(profile);
        }
        return toResponse(profile);
    }

    public List<CustomerProfileResponse> getAllCustomers() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(
                profile.getId(),
                profile.getUserId(),
                profile.getFullName(),
                profile.getEmail(),
                profile.getPhone(),
                profile.getAddress(),
                profile.getKycStatus(),
                List.copyOf(profile.getAccountNumbers()),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}