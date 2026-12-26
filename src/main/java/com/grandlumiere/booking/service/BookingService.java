package com.grandlumiere.booking.service;

import com.grandlumiere.booking.dto.BookingRequest;
import com.grandlumiere.booking.dto.BookingResponse;
import com.grandlumiere.booking.exception.ResourceNotFoundException;
import com.grandlumiere.booking.exception.SeatUnavailableException;
import com.grandlumiere.booking.model.Booking;
import com.grandlumiere.booking.model.Screening;
import com.grandlumiere.booking.model.Seat;
import com.grandlumiere.booking.model.SeatStatus;
import com.grandlumiere.booking.repository.BookingRepository;
import com.grandlumiere.booking.repository.ScreeningRepository;
import com.grandlumiere.booking.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class BookingService {
    private static final BigDecimal BOOKING_FEE = new BigDecimal("30.00");

    private final ScreeningRepository screeningRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    public BookingService(
            ScreeningRepository screeningRepository,
            SeatRepository seatRepository,
            BookingRepository bookingRepository,
            NotificationService notificationService) {
        this.screeningRepository = screeningRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        Screening screening = screeningRepository.findById(request.screeningId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Screening not found"));

        List<Long> distinctSeatIds = request.seatIds().stream()
                .distinct()
                .toList();

        List<Seat> seats = seatRepository.findForUpdateByScreeningAndIds(
                request.screeningId(),
                distinctSeatIds);

        if (seats.size() != distinctSeatIds.size()) {
            throw new SeatUnavailableException(
                    "One or more selected seats do not exist");
        }

        for (Seat seat : seats) {
            if (seat.getStatus() != SeatStatus.VACANT) {
                throw new SeatUnavailableException(
                        "Seat " + seat.code() + " is no longer available");
            }
        }

        seats.forEach(seat -> seat.setStatus(SeatStatus.OCCUPIED));

        BigDecimal subtotal = seats.stream()
                .map(Seat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal total = subtotal.add(BOOKING_FEE);
        String code = "GL-" + UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase(Locale.ROOT);

        Booking booking = new Booking(
                code,
                screening,
                seats.stream().map(Seat::getId).toList(),
                request.customerEmail(),
                request.customerName(),
                request.customerMobile(),
                subtotal,
                BOOKING_FEE,
                total,
                request.paymentMethod(),
                LocalDateTime.now());
        bookingRepository.save(booking);
        boolean notificationSent =
                notificationService.sendBookingConfirmation(booking);

        return new BookingResponse(
                code,
                subtotal,
                BOOKING_FEE,
                total,
                request.customerMobile(),
                notificationSent);
    }
}
