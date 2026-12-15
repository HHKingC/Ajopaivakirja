package fi.example.ajopaivakirja.service;

import fi.example.ajopaivakirja.dto.ChartBar;
import fi.example.ajopaivakirja.dto.TripStats;
import fi.example.ajopaivakirja.model.Trip;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * OMA TOIMINTO: tilastolaskenta.
 * Laskee keikoista kokonaiskilometrit, keskikulutuksen, euroa/km -tuoton
 * ja tuottavimman reitin. Ei käytä tietokantaa, joten sitä on helppo testata.
 */
@Service
public class StatsService {

    public TripStats calculate(List<Trip> trips) {
        int totalKm = trips.stream().mapToInt(Trip::getDistanceKm).sum();
        double totalFuel = trips.stream().mapToDouble(Trip::getFuelLiters).sum();
        int totalIncome = trips.stream().mapToInt(Trip::getIncome).sum();
        int totalFuelCost = trips.stream().mapToInt(Trip::getFuelCost).sum();
        int totalProfit = totalIncome - totalFuelCost;

        // Vältetään nollalla jako, kun päiväkirja on tyhjä
        double avgConsumption = totalKm == 0 ? 0 : round(totalFuel / totalKm * 100);
        double profitPerKm = totalKm == 0 ? 0 : round((double) totalProfit / totalKm);

        // Ryhmitellään keikat reitin mukaan ("Lähtö → Kohde") ja lasketaan reitin tulos
        Map<String, Integer> profitByRoute = trips.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getStartCity() + " → " + t.getEndCity(),
                        Collectors.summingInt(Trip::getProfit)));

        // Valitaan reitti, jonka yhteenlaskettu tulos on suurin
        Map.Entry<String, Integer> best = profitByRoute.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        return new TripStats(
                trips.size(),
                totalKm,
                round(totalFuel),
                totalIncome,
                totalFuelCost,
                totalProfit,
                avgConsumption,
                profitPerKm,
                best == null ? null : best.getKey(),
                best == null ? 0 : best.getValue());
    }

    /**
     * Muodostaa kaavion pylväät viimeisimmistä keikoista (lista on uusin ensin).
     * Pylväät palautetaan vanhimmasta uusimpaan, ja korkeus suhteutetaan suurimpaan tulokseen.
     */
    public List<ChartBar> profitBars(List<Trip> tripsNewestFirst, int limit) {
        List<Trip> recent = new ArrayList<>(tripsNewestFirst.stream().limit(limit).toList());
        Collections.reverse(recent);

        // Suurin itseisarvo (vähintään 1, ettei jaeta nollalla)
        int max = recent.stream().mapToInt(t -> Math.abs(t.getProfit())).max().orElse(1);
        max = Math.max(max, 1);

        List<ChartBar> bars = new ArrayList<>();
        for (Trip t : recent) {
            int height = (int) Math.round(Math.abs(t.getProfit()) * 100.0 / max);
            String label = t.getStartCity() + " → " + t.getEndCity();
            bars.add(new ChartBar(label, t.getProfit(), Math.max(height, 8)));
        }
        return bars;
    }

    /** Pyöristää kahteen desimaaliin. */
    private double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
