package com.grandlumiere.booking.repository;

import com.grandlumiere.booking.model.Screening;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

public interface ScreeningRepository extends JpaRepository<Screening, Long> {
    @Override
    @EntityGraph(attributePaths = "movie")
    java.util.Optional<Screening> findById(Long id);

    @EntityGraph(attributePaths = "movie")
    List<Screening> findByMovieIdOrderByShowTimeAsc(Long movieId);
}
