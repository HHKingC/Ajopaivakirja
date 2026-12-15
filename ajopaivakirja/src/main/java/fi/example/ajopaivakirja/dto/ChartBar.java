package fi.example.ajopaivakirja.dto;

/**
 * Yksi pylväs keikkojen tulos -kaaviossa.
 *
 * @param label      pylvään selite (reitti ja päivä)
 * @param profit     keikan tulos euroina
 * @param heightPct  pylvään korkeus prosentteina (10-100)
 */
public record ChartBar(String label, int profit, int heightPct) {
}
