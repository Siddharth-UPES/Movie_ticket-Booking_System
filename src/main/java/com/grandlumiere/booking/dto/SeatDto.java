package com.grandlumiere.booking.dto;

import com.grandlumiere.booking.model.Seat;

import java.math.BigDecimal;

public record SeatDto(
        Long id,
        String code,
        String rowLetter,
        int colNumber,
        String tier,
        BigDecimal price,
        String status) {
    public static SeatDto from(Seat seat) {
        return new SeatDto(
                seat.getId(),
                seat.code(),
                seat.getRowLetter(),
                seat.getColNumber(),
                seat.getTier().name(),
                seat.getPrice(),
                seat.getStatus().name());
    }
}
