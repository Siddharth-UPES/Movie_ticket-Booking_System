package com.grandlumiere.booking.dto;

import java.math.BigDecimal;

public record BookingResponse(
        String bookingCode,
        BigDecimal subtotal,
        BigDecimal bookingFee,
        BigDecimal totalAmount,
        String notificationMobile,
        boolean notificationSent) {
}
