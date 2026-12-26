package com.grandlumiere.booking.repository;

import com.grandlumiere.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @EntityGraph(
            attributePaths = {
                    "screening",
                    "screening.movie",
                    "seatIds"
            })
    Optional<Booking> findByBookingCode(String bookingCode);

    @EntityGraph(
            attributePaths = {
                    "screening",
                    "screening.movie",
                    "seatIds"
            })
    List<Booking> findByCustomerEmailOrderByCreatedAtDesc(
            String customerEmail);
}
