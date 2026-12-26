package com.grandlumiere.booking.repository;

import com.grandlumiere.booking.model.Seat;
import com.grandlumiere.booking.model.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByScreeningIdOrderByRowLetterAscColNumberAsc(Long screeningId);

    List<Seat> findByScreeningIdAndStatus(
            Long screeningId,
            SeatStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select seat
            from Seat seat
            where seat.screening.id = :screeningId
              and seat.id in :seatIds
            order by seat.id
            """)
    List<Seat> findForUpdateByScreeningAndIds(
            @Param("screeningId") Long screeningId,
            @Param("seatIds") List<Long> seatIds);
}
