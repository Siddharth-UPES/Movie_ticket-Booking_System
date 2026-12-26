package com.grandlumiere.booking.dto;

import com.grandlumiere.booking.model.Seat;

public record SeatRecommendation(
        SeatDto seat,
        double scoreOrder,
        int matchScore) {
    public static SeatRecommendation of(
            Seat seat,
            double scoreOrder,
            int matchScore) {
        return new SeatRecommendation(
                SeatDto.from(seat),
                scoreOrder,
                matchScore);
    }
}
