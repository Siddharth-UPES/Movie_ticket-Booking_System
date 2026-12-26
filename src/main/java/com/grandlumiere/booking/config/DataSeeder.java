package com.grandlumiere.booking.config;

import com.grandlumiere.booking.model.Customer;
import com.grandlumiere.booking.model.Movie;
import com.grandlumiere.booking.model.Screening;
import com.grandlumiere.booking.model.Seat;
import com.grandlumiere.booking.model.SeatStatus;
import com.grandlumiere.booking.model.SeatTier;
import com.grandlumiere.booking.repository.CustomerRepository;
import com.grandlumiere.booking.repository.MovieRepository;
import com.grandlumiere.booking.repository.ScreeningRepository;
import com.grandlumiere.booking.repository.SeatRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@Profile({"h2", "mysql", "default"})
public class DataSeeder implements CommandLineRunner {
    private static final Set<String> INITIAL_OCCUPIED = Set.of(
            "A2", "A3", "B5", "B6", "C1", "D6", "D9", "F8", "H3");

    private final MovieRepository movieRepository;
    private final ScreeningRepository screeningRepository;
    private final SeatRepository seatRepository;
    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataSeeder(
            MovieRepository movieRepository,
            ScreeningRepository screeningRepository,
            SeatRepository seatRepository,
            CustomerRepository customerRepository,
            BCryptPasswordEncoder passwordEncoder) {
        this.movieRepository = movieRepository;
        this.screeningRepository = screeningRepository;
        this.seatRepository = seatRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedCustomer();
        if (movieRepository.count() > 0) {
            return;
        }

        seedMovie(
                "Bhoot Bangla",
                "Horror · Comedy",
                148,
                8.5,
                "A strange mansion, an unsettling family secret, and a "
                        + "comic mystery unfold after a forgotten house reopens.",
                "/images/Bhoot%20Bangla.jpg",
                "UA",
                "Hindi");
        seedMovie(
                "Border 2",
                "War · Drama",
                162,
                8.8,
                "A courageous unit stands together through a fierce border "
                        + "mission where every decision changes lives.",
                "/images/Border%202.jpg",
                "UA",
                "Hindi");
        seedMovie(
                "Jailer 2",
                "Action · Thriller",
                154,
                8.6,
                "A disciplined officer returns to confront a powerful "
                        + "criminal network threatening an entire city.",
                "/images/Jailer%202.jpg",
                "UA",
                "Tamil");
        seedMovie(
                "Moana",
                "Animation · Adventure",
                107,
                8.7,
                "A fearless voyager sails beyond her island to restore "
                        + "balance and discover her own destiny.",
                "/images/Moana.jpg",
                "U",
                "English");
        seedMovie(
                "Obsession",
                "Thriller · Drama",
                118,
                7.8,
                "A carefully guarded relationship begins to unravel when "
                        + "an irresistible secret comes to light.",
                "/images/Obsession.jpg",
                "A",
                "English");
        seedMovie(
                "Resident Evil",
                "Action · Horror",
                127,
                8.2,
                "Survivors enter an abandoned laboratory where a terrifying "
                        + "experiment has escaped containment.",
                "/images/Resident%20Evil.jpg",
                "A",
                "English");
        seedMovie(
                "Spider-Man Brand New Day",
                "Action · Adventure",
                140,
                9.0,
                "A familiar hero begins a new chapter while a dangerous "
                        + "threat pushes him to redefine his limits.",
                "/images/Spider-Man%20Brand%20New%20Day.jpg",
                "UA",
                "English");
        seedMovie(
                "Star Wars",
                "Sci-Fi · Adventure",
                155,
                9.1,
                "A distant galaxy faces a new battle as heroes and rebels "
                        + "rise to protect the future of the universe.",
                "/images/Star%20Wars.jpg",
                "UA",
                "English");
        seedMovie(
                "The Devil Wears Prada 2",
                "Comedy · Drama",
                122,
                8.4,
                "A high-pressure fashion world returns with sharper rivalries, "
                        + "new ambitions, and unexpected second chances.",
                "/images/The%20Devil%20Wears%20Prada%202.jpg",
                "UA",
                "English");
        seedMovie(
                "The Super Mario Galaxy Movie",
                "Animation · Adventure",
                116,
                8.8,
                "Mario and his friends travel beyond the stars for a colorful "
                        + "adventure across an entire galaxy.",
                "/images/The%20Super%20Mario%20Galaxy%20Movie.jpg",
                "U",
                "English");
        seedMovie(
                "The Vaan",
                "Drama · Mystery",
                132,
                8.1,
                "A quiet coastal town hides a mystery that pulls a returning "
                        + "traveler into a dangerous search for the truth.",
                "/images/The%20Vaan.jpg",
                "UA",
                "Tamil");
        seedMovie(
                "Toxic",
                "Action · Crime",
                139,
                8.3,
                "A ruthless criminal empire collides with a former outsider "
                        + "who is determined to control the city.",
                "/images/Toxic.jpg",
                "A",
                "Hindi");
        seedMovie(
                "Vishwanath & Sons",
                "Family · Drama",
                144,
                8.5,
                "Three generations of one family confront old promises, "
                        + "modern dreams, and the bonds that hold them together.",
                "/images/Vishwanath%20%26%20Sons.jpg",
                "UA",
                "Hindi");
        seedMovie(
                "Welcome to the jungle",
                "Comedy · Adventure",
                149,
                8.0,
                "An unexpected expedition turns into a wild journey filled "
                        + "with comic chaos, friendship, and survival.",
                "/images/Welcome%20to%20the%20jungle.jpg",
                "UA",
                "Hindi");
    }

    private void seedCustomer() {
        if (customerRepository.count() == 0) {
            customerRepository.save(new Customer(
                    "demo@grandlumiere.com",
                    "Alex Morgan",
                    passwordEncoder.encode("movie123"),
                    "+91 98765 43210"));
        }
    }

    private void seedMovie(
            String title,
            String genre,
            int runtimeMinutes,
            double rating,
            String synopsis,
            String posterUrl,
            String certificate,
            String language) {
        Movie movie = movieRepository.save(new Movie(
                title,
                genre,
                runtimeMinutes,
                rating,
                synopsis,
                posterUrl,
                certificate,
                language));

        LocalDate showDate = LocalDate.now().plusDays(1);
        Screening screeningOne = screeningRepository.save(new Screening(
                movie,
                "Screen 03",
                "Dolby Atmos",
                LocalDateTime.of(showDate, LocalTime.of(19, 30)),
                new BigDecimal("220.00")));
        Screening screeningTwo = screeningRepository.save(new Screening(
                movie,
                "Screen 03",
                "Standard 2D",
                LocalDateTime.of(showDate, LocalTime.of(22, 15)),
                new BigDecimal("180.00")));

        seedSeats(screeningOne);
        seedSeats(screeningTwo);
    }

    private void seedSeats(Screening screening) {
        List<Seat> seats = new ArrayList<>();
        for (char row = 'A'; row <= 'H'; row++) {
            for (int column = 1; column <= 10; column++) {
                String code = row + String.valueOf(column);
                SeatTier tier = row <= 'B'
                        ? SeatTier.STANDARD
                        : row <= 'F'
                                ? SeatTier.PRIME
                                : SeatTier.VIP;
                BigDecimal price = switch (tier) {
                    case STANDARD -> new BigDecimal("220.00");
                    case PRIME -> new BigDecimal("280.00");
                    case VIP -> new BigDecimal("340.00");
                };
                SeatStatus status = INITIAL_OCCUPIED.contains(code)
                        ? SeatStatus.OCCUPIED
                        : SeatStatus.VACANT;
                seats.add(new Seat(
                        screening,
                        String.valueOf(row),
                        column,
                        tier,
                        price,
                        status));
            }
        }
        seatRepository.saveAll(seats);
    }
}
