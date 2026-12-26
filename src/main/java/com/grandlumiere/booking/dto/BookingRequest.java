package com.grandlumiere.booking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BookingRequest(
        @NotNull Long screeningId,
        @NotEmpty List<@NotNull Long> seatIds,
        @Email @NotBlank String customerEmail,
        @NotBlank String customerName,
        @NotBlank String customerMobile,
        @NotBlank String paymentMethod) {
}
