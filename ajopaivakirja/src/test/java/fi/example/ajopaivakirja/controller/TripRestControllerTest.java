package fi.example.ajopaivakirja.controller;

import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Trip;
import fi.example.ajopaivakirja.repository.TripRepository;
import fi.example.ajopaivakirja.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integraatiotestit REST-rajapinnalle: koko sovellus käynnistetään, mutta
 * HTTP-kutsut tehdään MockMvc:llä. @Transactional peruu tietokantamuutokset testin jälkeen.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TripRestControllerTest {

    private static final String VALID_TRIP = """
            {"tripDate":"2026-12-01","startCity":"Berliini","endCity":"Varsova",
             "cargo":"Koneet","distanceKm":575,"fuelLiters":190.5,
             "income":4200,"fuelCost":310,"damagePercent":2}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripRepository tripRepository;

    @BeforeEach
    void setUp() {
        userRepository.save(new AppUser("testikuski", "hash"));
    }

    @Test
    void unauthenticatedRequestGets401() throws Exception {
        mockMvc.perform(get("/api/trips"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testikuski")
    void createsTripAndListsIt() throws Exception {
        mockMvc.perform(post("/api/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_TRIP))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.profit").value(3890))   // 4200 - 310
                .andExpect(jsonPath("$.startCity").value("Berliini"));

        mockMvc.perform(get("/api/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @WithMockUser(username = "testikuski")
    void rejectsInvalidTrip() throws Exception {
        // Matka 0 km rikkoo validointisäännön
        String invalid = VALID_TRIP.replace("\"distanceKm\":575", "\"distanceKm\":0");
        mockMvc.perform(post("/api/trips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testikuski")
    void cannotReadOrDeleteOtherUsersTrip() throws Exception {
        // Toisen käyttäjän keikka
        AppUser other = userRepository.save(new AppUser("toinenkuski", "hash"));
        Trip t = new Trip();
        t.setOwner(other);
        t.setTripDate(LocalDate.of(2026, 1, 1));
        t.setStartCity("A");
        t.setEndCity("B");
        t.setDistanceKm(100);
        t.setFuelLiters(30.0);
        t.setIncome(100);
        t.setFuelCost(10);
        t = tripRepository.save(t);

        mockMvc.perform(get("/api/trips/" + t.getId())).andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/trips/" + t.getId())).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "testikuski")
    void statsEndpointReturnsTotals() throws Exception {
        mockMvc.perform(post("/api/trips").contentType(MediaType.APPLICATION_JSON).content(VALID_TRIP))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tripCount").value(1))
                .andExpect(jsonPath("$.totalKm").value(575))
                .andExpect(jsonPath("$.totalProfit").value(3890));
    }
}
