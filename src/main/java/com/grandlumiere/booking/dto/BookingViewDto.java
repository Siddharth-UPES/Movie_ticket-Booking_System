package com.grandlumiere.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingViewDto(
        String bookingCode,
        Long screeningId,
        String movieTitle,
        String posterUrl,
        LocalDateTime showTime,
        String hallName,
        List<String> seatCodes,
        BigDecimal subtotal,
        BigDecimal bookingFee,
        BigDecimal totalAmount,
        String paymentMethod,
        LocalDateTime createdAt) {
}
