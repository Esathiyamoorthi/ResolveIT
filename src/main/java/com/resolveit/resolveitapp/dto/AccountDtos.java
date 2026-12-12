package com.resolveit.resolveitapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AccountDtos {
    private AccountDtos() {}

    public record ProfileUpdateRequest(
            @NotBlank @Size(min = 3, max = 50, message = "Full name must be between 3 and 50 characters") String fullName,
            @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "Enter a valid 10-digit phone number") String phone) {}

    public record PasswordChangeRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 20, message = "New password must be between 8 and 20 characters") String newPassword) {}

    public record AvailabilityRequest(boolean available) {}

    public record EnabledRequest(boolean enabled) {}
}
