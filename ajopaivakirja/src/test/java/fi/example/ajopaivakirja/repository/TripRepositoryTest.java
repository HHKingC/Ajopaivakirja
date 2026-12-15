package fi.example.ajopaivakirja.repository;

import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Trip;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Testaa tietokantahaut H2-muistitietokannalla (@DataJpaTest ladataan vain JPA-osa). */
@DataJpaTest
class TripRepositoryTest {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    private AppUser kuski;
    private AppUser toinen;

    @BeforeEach
    void setUp() {
        kuski = userRepository.save(new AppUser("kuski1", "hash"));
        toinen = userRepository.save(new AppUser("kuski2", "hash"));
    }

    private Trip saveTrip(AppUser owner, LocalDate date, String to) {
        Trip t = new Trip();
        t.setOwner(owner);
        t.setTripDate(date);
        t.setStartCity("Berliini");
        t.setEndCity(to);
        t.setDistanceKm(100);
        t.setFuelLiters(30.0);
        t.setIncome(500);
        t.setFuelCost(50);
        return tripRepository.save(t);
    }

    @Test
    void findsOnlyOwnTripsNewestFirst() {
        saveTrip(kuski, LocalDate.of(2026, 1, 1), "Varsova");
        saveTrip(kuski, LocalDate.of(2026, 3, 1), "Praha");
        saveTrip(toinen, LocalDate.of(2026, 2, 1), "Wien");

        List<Trip> trips = tripRepository.findByOwnerOrderByTripDateDescIdDesc(kuski);

        assertEquals(2, trips.size());
        assertEquals("Praha", trips.get(0).getEndCity());   // uusin ensin
        assertEquals("Varsova", trips.get(1).getEndCity());
    }

    @Test
    void cannotFindOtherUsersTripById() {
        Trip t = saveTrip(toinen, LocalDate.of(2026, 2, 1), "Wien");

        assertTrue(tripRepository.findByIdAndOwner(t.getId(), toinen).isPresent());
        assertTrue(tripRepository.findByIdAndOwner(t.getId(), kuski).isEmpty());
    }

    @Test
    void usernameLookupWorks() {
        assertTrue(userRepository.existsByUsername("kuski1"));
        assertFalse(userRepository.existsByUsername("olematon"));
    }
}
