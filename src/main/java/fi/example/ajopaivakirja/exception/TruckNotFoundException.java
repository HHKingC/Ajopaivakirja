package fi.example.ajopaivakirja.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Heitetään, kun autoa ei löydy tai se ei kuulu kirjautuneelle käyttäjälle. Palauttaa HTTP 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class TruckNotFoundException extends RuntimeException {

    public TruckNotFoundException(Long id) {
        super("Autoa " + id + " ei löydy");
    }
}
