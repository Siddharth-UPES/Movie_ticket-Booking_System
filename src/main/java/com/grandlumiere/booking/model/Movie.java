package com.grandlumiere.booking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "movies")
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String genre;

    @Column(nullable = false)
    private int runtimeMinutes;

    @Column(nullable = false)
    private double rating;

    @Column(nullable = false, length = 2000)
    private String synopsis;

    private String posterUrl;
    private String certificate;
    private String language;
    private boolean active = true;

    @OneToMany(mappedBy = "movie")
    private List<Screening> screenings = new ArrayList<>();

    protected Movie() {
    }

    public Movie(
            String title,
            String genre,
            int runtimeMinutes,
            double rating,
            String synopsis,
            String posterUrl,
            String certificate,
            String language) {
        this.title = title;
        this.genre = genre;
        this.runtimeMinutes = runtimeMinutes;
        this.rating = rating;
        this.synopsis = synopsis;
        this.posterUrl = posterUrl;
        this.certificate = certificate;
        this.language = language;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public int getRuntimeMinutes() {
        return runtimeMinutes;
    }

    public double getRating() {
        return rating;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public String getCertificate() {
        return certificate;
    }

    public String getLanguage() {
        return language;
    }

    public boolean isActive() {
        return active;
    }

    public List<Screening> getScreenings() {
        return screenings;
    }
}
