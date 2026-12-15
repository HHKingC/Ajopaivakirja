package fi.example.ajopaivakirja.service;

import fi.example.ajopaivakirja.model.Trip;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * OMA TOIMINTO: ajopäiväkirjan vienti CSV-tiedostoon.
 * Erotinmerkki on puolipiste, jotta suomalainen Excel avaa tiedoston oikein.
 */
@Service
public class CsvExportService {

    private static final String HEADER =
            "Päivämäärä;Mistä;Minne;Rahti;Kuorma-auto;Matka (km);Polttoaine (l);"
                    + "Tulot (€);Polttoainekulut (€);Tulos (€);Kulutus (l/100km);Vauriot (%)\n";

    /** Muodostaa CSV-sisällön tavuina. Alussa on BOM, jotta Excel tunnistaa UTF-8:n (ä, ö). */
    public byte[] toCsv(List<Trip> trips) {
        StringBuilder sb = new StringBuilder("\uFEFF").append(HEADER);
        for (Trip t : trips) {
            sb.append(t.getTripDate()).append(';')
                    .append(clean(t.getStartCity())).append(';')
                    .append(clean(t.getEndCity())).append(';')
                    .append(clean(t.getCargo())).append(';')
                    .append(clean(t.getTruckName())).append(';')
                    .append(t.getDistanceKm()).append(';')
                    .append(t.getFuelLiters()).append(';')
                    .append(t.getIncome()).append(';')
                    .append(t.getFuelCost()).append(';')
                    .append(t.getProfit()).append(';')
                    .append(t.getConsumptionPer100Km()).append(';')
                    .append(t.getDamagePercent()).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Poistaa erotinmerkit ja rivinvaihdot, jotta ne eivät riko CSV-rakennetta. Suojaa myös kaava-injektiolta. */
    private String clean(String value) {
        if (value == null) {
            return "";
        }
        String s = value.replace(';', ',').replace('\n', ' ').replace('\r', ' ');
        // Excel tulkitsee =, +, - ja @ -alkuiset solut kaavoiksi
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        return s;
    }
}
