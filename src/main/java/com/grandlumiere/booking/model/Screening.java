package com.grandlumiere.booking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "screenings")
public class Screening {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @Column(nullable = false)
    private String hallName;

    @Column(nullable = false)
    private String format;

    @Column(nullable = false)
    private LocalDateTime showTime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @OneToMany(mappedBy = "screening")
    private List<Seat> seats = new ArrayList<>();

    protected Screening() {
    }

    public Screening(
            Movie movie,
            String hallName,
            String format,
            LocalDateTime showTime,
            BigDecimal basePrice) {
        this.movie = movie;
        this.hallName = hallName;
        this.format = format;
        this.showTime = showTime;
        this.basePrice = basePrice;
    }

    public Long getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public String getHallName() {
        return hallName;
    }

    public String getFormat() {
        return format;
    }

    public LocalDateTime getShowTime() {
        return showTime;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public List<Seat> getSeats() {
        return seats;
    }
}
