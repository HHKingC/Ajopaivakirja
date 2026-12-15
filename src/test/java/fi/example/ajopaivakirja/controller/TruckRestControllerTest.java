package fi.example.ajopaivakirja.controller;

import com.jayway.jsonpath.JsonPath;
import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.model.Truck;
import fi.example.ajopaivakirja.repository.TruckRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Integraatiotestit autojen REST-rajapinnalle ja auton liittämiselle keikkaan. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TruckRestControllerTest {

    private static final String TRUCK = """
            {"name":"Pekka","brand":"Scania","model":"S 730","licensePlate":"abc-123",
             "horsepower":730,"fuelTankLiters":900,"odometerKm":120000,
             "purchasePrice":180000,"color":"#0b5d6b","notes":"Lempiauto"}
            """;

    /** Keikka, jonka auto-id täydennetään testissä. */
    private static final String TRIP_TEMPLATE = """
            {"tripDate":"2026-12-01","startCity":"Berliini","endCity":"Varsova",
             "distanceKm":575,"fuelLiters":190.5,"income":4200,"fuelCost":310,
             "truckId":%s}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TruckRepository truckRepository;

    @BeforeEach
    void setUp() {
        userRepository.save(new AppUser("testikuski", "hash"));
    }

    /** Luo auton REST-rajapinnan kautta ja palauttaa sen id:n. */
    private long createTruck() throws Exception {
        String body = mockMvc.perform(post("/api/trucks")
                        .contentType(MediaType.APPLICATION_JSON).content(TRUCK))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void unauthenticatedRequestGets401() throws Exception {
        mockMvc.perform(get("/api/trucks")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testikuski")
    void createsTruckWithOwnDetails() throws Exception {
        mockMvc.perform(post("/api/trucks").contentType(MediaType.APPLICATION_JSON).content(TRUCK))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Pekka"))
                .andExpect(jsonPath("$.licensePlate").value("ABC-123"))   // muutetaan isoiksi kirjaimiksi
                .andExpect(jsonPath("$.horsepower").value(730))
                .andExpect(jsonPath("$.odometerKm").value(120000));

        mockMvc.perform(get("/api/trucks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @WithMockUser(username = "testikuski")
    void rejectsTruckWithoutNameOrWithBadColor() throws Exception {
        mockMvc.perform(post("/api/trucks").contentType(MediaType.APPLICATION_JSON)
                        .content(TRUCK.replace("\"name\":\"Pekka\"", "\"name\":\"\"")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/trucks").contentType(MediaType.APPLICATION_JSON)
                        .content(TRUCK.replace("#0b5d6b", "red")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testikuski")
    void tripCanBeLinkedToTruck() throws Exception {
        long truckId = createTruck();

        mockMvc.perform(post("/api/trips").contentType(MediaType.APPLICATION_JSON)
                        .content(TRIP_TEMPLATE.formatted(truckId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.truckId").value(truckId))
                .andExpect(jsonPath("$.truckName").value("Pekka"));
    }

    @Test
    @WithMockUser(username = "testikuski")
    void deletingTruckKeepsTripsButClearsTruck() throws Exception {
        long truckId = createTruck();
        mockMvc.perform(post("/api/trips").contentType(MediaType.APPLICATION_JSON)
                .content(TRIP_TEMPLATE.formatted(truckId))).andExpect(status().isCreated());

        mockMvc.perform(delete("/api/trucks/" + truckId)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/trips"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].truckId").doesNotExist());
    }

    @Test
    @WithMockUser(username = "testikuski")
    void cannotUseOtherUsersTruck() throws Exception {
        // Toisen käyttäjän auto
        AppUser other = userRepository.save(new AppUser("toinenkuski", "hash"));
        Truck foreign = new Truck();
        foreign.setName("Vieras");
        foreign.setOwner(other);
        foreign = truckRepository.save(foreign);

        // Autoa ei voi lukea, eikä sitä voi liittää omaan keikkaan
        mockMvc.perform(get("/api/trucks/" + foreign.getId())).andExpect(status().isNotFound());
        mockMvc.perform(post("/api/trips").contentType(MediaType.APPLICATION_JSON)
                        .content(TRIP_TEMPLATE.formatted(foreign.getId())))
                .andExpect(status().isNotFound());
    }
}
