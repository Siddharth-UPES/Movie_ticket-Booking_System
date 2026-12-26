package com.grandlumiere.booking.controller;

import com.grandlumiere.booking.dto.BookingRequest;
import com.grandlumiere.booking.dto.BookingResponse;
import com.grandlumiere.booking.dto.BookingViewDto;
import com.grandlumiere.booking.dto.MovieDto;
import com.grandlumiere.booking.dto.SeatDto;
import com.grandlumiere.booking.dto.SeatRecommendation;
import com.grandlumiere.booking.exception.ResourceNotFoundException;
import com.grandlumiere.booking.model.Booking;
import com.grandlumiere.booking.model.Customer;
import com.grandlumiere.booking.model.Seat;
import com.grandlumiere.booking.repository.BookingRepository;
import com.grandlumiere.booking.repository.MovieRepository;
import com.grandlumiere.booking.repository.SeatRepository;
import com.grandlumiere.booking.service.BookingService;
import com.grandlumiere.booking.service.SeatRecommendationService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final MovieRepository movieRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final SeatRecommendationService recommendationService;
    private final BookingService bookingService;

    public ApiController(
            MovieRepository movieRepository,
            SeatRepository seatRepository,
            BookingRepository bookingRepository,
            SeatRecommendationService recommendationService,
            BookingService bookingService) {
        this.movieRepository = movieRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.recommendationService = recommendationService;
        this.bookingService = bookingService;
    }

    @GetMapping("/movies")
    public List<MovieDto> movies() {
        return movieRepository.findByActiveTrueOrderByIdAsc()
                .stream()
                .map(MovieDto::from)
                .toList();
    }

    @GetMapping("/screenings/{id}/seats")
    public List<SeatDto> seats(@PathVariable Long id) {
        return seatRepository.findByScreeningIdOrderByRowLetterAscColNumberAsc(id)
                .stream()
                .map(SeatDto::from)
                .toList();
    }

    @GetMapping("/screenings/{id}/alternatives")
    public List<SeatRecommendation> alternatives(
            @PathVariable Long id,
            @RequestParam String seat) {
        return recommendationService.findNearestAlternatives(id, seat);
    }

    @GetMapping("/bookings")
    public List<BookingViewDto> bookings(HttpSession session) {
        Customer customer = (Customer) session.getAttribute("customer");
        return bookingRepository
                .findByCustomerEmailOrderByCreatedAtDesc(customer.getEmail())
                .stream()
                .map(this::toView)
                .toList();
    }

    @GetMapping("/bookings/{bookingCode}")
    public BookingViewDto booking(
            @PathVariable String bookingCode,
            HttpSession session) {
        Customer customer = (Customer) session.getAttribute("customer");
        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .filter(item -> item.getCustomerEmail()
                        .equalsIgnoreCase(customer.getEmail()))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));
        return toView(booking);
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(
            @Valid @RequestBody BookingRequest request,
            HttpSession session) {
        Customer customer = (Customer) session.getAttribute("customer");
        BookingRequest authenticatedRequest = new BookingRequest(
                request.screeningId(),
                request.seatIds(),
                customer.getEmail(),
                customer.getName(),
                customer.getMobileNumber(),
                request.paymentMethod());
        return bookingService.createBooking(authenticatedRequest);
    }

    private BookingViewDto toView(Booking booking) {
        Map<Long, String> codesById = seatRepository
                .findAllById(booking.getSeatIds())
                .stream()
                .collect(Collectors.toMap(Seat::getId, Seat::code));
        List<String> seatCodes = booking.getSeatIds().stream()
                .map(codesById::get)
                .filter(java.util.Objects::nonNull)
                .toList();

        return new BookingViewDto(
                booking.getBookingCode(),
                booking.getScreening().getId(),
                booking.getScreening().getMovie().getTitle(),
                booking.getScreening().getMovie().getPosterUrl(),
                booking.getScreening().getShowTime(),
                booking.getScreening().getHallName(),
                seatCodes,
                booking.getSubtotal(),
                booking.getBookingFee(),
                booking.getTotalAmount(),
                booking.getPaymentMethod(),
                booking.getCreatedAt());
    }
}
