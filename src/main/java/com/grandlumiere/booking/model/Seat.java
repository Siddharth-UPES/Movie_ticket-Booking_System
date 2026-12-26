package com.grandlumiere.booking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(
        name = "seats",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"screening_id", "row_letter", "col_number"}))
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screening_id", nullable = false)
    private Screening screening;

    @Column(name = "row_letter", nullable = false)
    private String rowLetter;

    @Column(name = "col_number", nullable = false)
    private int colNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatTier tier;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status;

    protected Seat() {
    }

    public Seat(
            Screening screening,
            String rowLetter,
            int colNumber,
            SeatTier tier,
            BigDecimal price,
            SeatStatus status) {
        this.screening = screening;
        this.rowLetter = rowLetter;
        this.colNumber = colNumber;
        this.tier = tier;
        this.price = price;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Screening getScreening() {
        return screening;
    }

    public String getRowLetter() {
        return rowLetter;
    }

    public int getColNumber() {
        return colNumber;
    }

    public SeatTier getTier() {
        return tier;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public String code() {
        return rowLetter + colNumber;
    }
}
