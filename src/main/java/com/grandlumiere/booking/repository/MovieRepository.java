package com.grandlumiere.booking.repository;

import com.grandlumiere.booking.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    @EntityGraph(attributePaths = "screenings")
    List<Movie> findByActiveTrueOrderByIdAsc();

    @Override
    @EntityGraph(attributePaths = "screenings")
    java.util.Optional<Movie> findById(Long id);
}
