package com.grandlumiere.booking.dto;

import com.grandlumiere.booking.model.Movie;
import com.grandlumiere.booking.model.Screening;

import java.time.LocalDateTime;
import java.util.List;

public record MovieDto(
        Long id,
        String title,
        String genre,
        int runtimeMinutes,
        double rating,
        String synopsis,
        String posterUrl,
        String certificate,
        String language,
        List<ScreeningDto> screenings) {
    public static MovieDto from(Movie movie) {
        return new MovieDto(
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getRuntimeMinutes(),
                movie.getRating(),
                movie.getSynopsis(),
                movie.getPosterUrl(),
                movie.getCertificate(),
                movie.getLanguage(),
                movie.getScreenings().stream()
                        .map(ScreeningDto::from)
                        .toList());
    }

    public record ScreeningDto(
            Long id,
            String hallName,
            String format,
            LocalDateTime showTime,
            String basePrice) {
        public static ScreeningDto from(Screening screening) {
            return new ScreeningDto(
                    screening.getId(),
                    screening.getHallName(),
                    screening.getFormat(),
                    screening.getShowTime(),
                    screening.getBasePrice().toPlainString());
        }
    }
}
