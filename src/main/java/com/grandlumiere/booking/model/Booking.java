package com.grandlumiere.booking.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String bookingCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screening_id", nullable = false)
    private Screening screening;

    @ElementCollection
    @CollectionTable(
            name = "booking_seats",
            joinColumns = @JoinColumn(name = "booking_id"))
    @Column(name = "seat_id")
    private List<Long> seatIds = new ArrayList<>();

    @Column(nullable = false)
    private String customerEmail;

    private String customerName;
    private String customerMobile;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal bookingFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String paymentMethod;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Booking() {
    }

    public Booking(
            String bookingCode,
            Screening screening,
            List<Long> seatIds,
            String customerEmail,
            String customerName,
            String customerMobile,
            BigDecimal subtotal,
            BigDecimal bookingFee,
            BigDecimal totalAmount,
            String paymentMethod,
            LocalDateTime createdAt) {
        this.bookingCode = bookingCode;
        this.screening = screening;
        this.seatIds = new ArrayList<>(seatIds);
        this.customerEmail = customerEmail;
        this.customerName = customerName;
        this.customerMobile = customerMobile;
        this.subtotal = subtotal;
        this.bookingFee = bookingFee;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public Screening getScreening() {
        return screening;
    }

    public List<Long> getSeatIds() {
        return seatIds;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerMobile() {
        return customerMobile;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getBookingFee() {
        return bookingFee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
