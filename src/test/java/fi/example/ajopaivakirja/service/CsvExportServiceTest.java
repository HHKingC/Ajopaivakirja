package fi.example.ajopaivakirja.service;

import fi.example.ajopaivakirja.model.Trip;
import fi.example.ajopaivakirja.model.Truck;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testaa CSV-viennin muotoilun. */
class CsvExportServiceTest {

    private final CsvExportService service = new CsvExportService();

    private Trip sample(String cargo) {
        Trip t = new Trip();
        t.setTripDate(LocalDate.of(2026, 1, 15));
        t.setStartCity("Berliini");
        t.setEndCity("Varsova");
        t.setCargo(cargo);
        Truck truck = new Truck();
        truck.setName("Pekka");
        t.setTruck(truck);
        t.setDistanceKm(500);
        t.setFuelLiters(150.0);
        t.setIncome(4000);
        t.setFuelCost(300);
        t.setDamagePercent(1);
        return t;
    }

    @Test
    void containsHeaderAndOneRowPerTrip() {
        String csv = new String(service.toCsv(List.of(sample("Koneet"), sample("Osat"))), StandardCharsets.UTF_8);
        String[] lines = csv.split("\n");
        assertEquals(3, lines.length);                      // otsikko + 2 riviä
        assertTrue(lines[1].startsWith("2026-01-15;Berliini;Varsova;Koneet;Pekka;500"));
    }

    @Test
    void protectsAgainstSeparatorAndFormulaInjection() {
        String csv = new String(service.toCsv(List.of(sample("=1+1;paha"))), StandardCharsets.UTF_8);
        assertTrue(csv.contains("'=1+1,paha"));
    }
}
