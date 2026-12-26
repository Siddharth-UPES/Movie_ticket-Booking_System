package com.grandlumiere.booking.service;

import com.grandlumiere.booking.dto.SeatRecommendation;
import com.grandlumiere.booking.exception.ResourceNotFoundException;
import com.grandlumiere.booking.model.Seat;
import com.grandlumiere.booking.model.SeatStatus;
import com.grandlumiere.booking.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class SeatRecommendationService {
    private final SeatRepository seatRepository;

    public SeatRecommendationService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public List<SeatRecommendation> findNearestAlternatives(
            Long screeningId,
            String occupiedSeatCode) {
        if (occupiedSeatCode == null
                || occupiedSeatCode.length() < 2
                || !Character.isLetter(occupiedSeatCode.charAt(0))) {
            throw new IllegalArgumentException("Invalid seat code");
        }

        int targetRow =
                Character.toUpperCase(occupiedSeatCode.charAt(0)) - 'A';
        int targetCol;
        try {
            targetCol = Integer.parseInt(occupiedSeatCode.substring(1));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid seat code", exception);
        }

        return seatRepository.findByScreeningIdAndStatus(
                        screeningId,
                        SeatStatus.VACANT)
                .stream()
                .map(seat -> {
                    int row =
                            seat.getRowLetter().charAt(0) - 'A';
                    int column = seat.getColNumber();
                    double distance =
                            Math.abs(row - targetRow) * 1.4
                                    + Math.abs(column - targetCol);
                    double centerPenalty =
                            Math.abs(column - 5.5) * 0.15;
                    int matchScore = (int) Math.max(
                            72,
                            Math.round(
                                    99 - (distance + centerPenalty) * 4));
                    return SeatRecommendation.of(
                            seat,
                            distance + centerPenalty,
                            matchScore);
                })
                .sorted(Comparator.comparingDouble(
                        SeatRecommendation::scoreOrder))
                .limit(3)
                .toList();
    }
}
