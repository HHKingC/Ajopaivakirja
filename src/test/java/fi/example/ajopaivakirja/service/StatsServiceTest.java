package fi.example.ajopaivakirja.service;

import fi.example.ajopaivakirja.dto.ChartBar;
import fi.example.ajopaivakirja.dto.TripStats;
import fi.example.ajopaivakirja.model.Trip;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Yksikkötestit tilastolaskennalle. Ei tarvitse Springiä eikä tietokantaa. */
class StatsServiceTest {

    private final StatsService statsService = new StatsService();

    /** Apumetodi testikeikan luomiseen. */
    private Trip trip(String from, String to, int km, double fuel, int income, int fuelCost) {
        Trip t = new Trip();
        t.setStartCity(from);
        t.setEndCity(to);
        t.setDistanceKm(km);
        t.setFuelLiters(fuel);
        t.setIncome(income);
        t.setFuelCost(fuelCost);
        return t;
    }

    @Test
    void emptyListGivesZeroStats() {
        TripStats stats = statsService.calculate(List.of());
        assertEquals(0, stats.tripCount());
        assertEquals(0, stats.avgConsumption());
        assertNull(stats.bestRoute());
    }

    @Test
    void calculatesTotalsAndAverages() {
        TripStats stats = statsService.calculate(List.of(
                trip("Berliini", "Varsova", 500, 150, 4000, 300),
                trip("Pariisi", "Lyon", 500, 200, 2000, 400)));

        assertEquals(2, stats.tripCount());
        assertEquals(1000, stats.totalKm());
        assertEquals(350.0, stats.totalFuelLiters());
        assertEquals(5300, stats.totalProfit());          // 6000 - 700
        assertEquals(35.0, stats.avgConsumption());       // 350 l / 1000 km * 100
        assertEquals(5.3, stats.profitPerKm());
    }

    @Test
    void findsMostProfitableRoute() {
        TripStats stats = statsService.calculate(List.of(
                trip("Berliini", "Varsova", 500, 150, 4000, 300),
                trip("Berliini", "Varsova", 500, 150, 3000, 300),
                trip("Pariisi", "Lyon", 450, 140, 2000, 200)));

        assertEquals("Berliini → Varsova", stats.bestRoute());
        assertEquals(6400, stats.bestRouteProfit());      // (4000-300) + (3000-300)
    }

    @Test
    void tripCalculatesConsumptionAndProfit() {
        Trip t = trip("A", "B", 200, 60, 1000, 100);
        assertEquals(30.0, t.getConsumptionPer100Km());
        assertEquals(900, t.getProfit());
    }

    @Test
    void profitBarsAreOldestFirstAndScaledToLargestProfit() {
        // Lista on uusin ensin: 2000 €, sitten 1000 €
        List<ChartBar> bars = statsService.profitBars(List.of(
                trip("A", "B", 100, 30, 2000, 0),
                trip("C", "D", 100, 30, 1000, 0)), 12);

        assertEquals(2, bars.size());
        assertEquals("C → D", bars.get(0).label());        // vanhin ensin
        assertEquals(50, bars.get(0).heightPct());          // 1000 / 2000
        assertEquals(100, bars.get(1).heightPct());         // suurin tulos = 100 %
    }

    @Test
    void profitBarsRespectLimit() {
        List<Trip> trips = List.of(
                trip("A", "B", 100, 30, 100, 0),
                trip("A", "B", 100, 30, 100, 0),
                trip("A", "B", 100, 30, 100, 0));
        assertEquals(2, statsService.profitBars(trips, 2).size());
    }
}
