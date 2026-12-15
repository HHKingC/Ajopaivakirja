package fi.example.ajopaivakirja.dto;

/**
 * Ajopäiväkirjan yhteenvetotilastot.
 *
 * @param tripCount          keikkojen määrä
 * @param totalKm            ajetut kilometrit yhteensä
 * @param totalFuelLiters    kulutettu polttoaine yhteensä
 * @param totalIncome        tulot yhteensä (€)
 * @param totalFuelCost      polttoainekulut yhteensä (€)
 * @param totalProfit        tulos yhteensä (€)
 * @param avgConsumption     keskikulutus (l/100 km)
 * @param profitPerKm        keskimääräinen tulos kilometriä kohti (€/km)
 * @param bestRoute          tuottavin reitti (suurin yhteenlaskettu tulos) tai null
 * @param bestRouteProfit    tuottavimman reitin tulos (€)
 */
public record TripStats(
        int tripCount,
        int totalKm,
        double totalFuelLiters,
        int totalIncome,
        int totalFuelCost,
        int totalProfit,
        double avgConsumption,
        double profitPerKm,
        String bestRoute,
        int bestRouteProfit) {
}
