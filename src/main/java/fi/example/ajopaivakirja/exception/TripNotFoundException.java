package fi.example.ajopaivakirja.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Heitetään, kun keikkaa ei löydy tai se ei kuulu kirjautuneelle käyttäjälle. Palauttaa HTTP 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class TripNotFoundException extends RuntimeException {

    public TripNotFoundException(Long id) {
        super("Keikkaa " + id + " ei löydy");
    }
}
