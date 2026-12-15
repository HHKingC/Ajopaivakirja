package fi.example.ajopaivakirja;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sovelluksen käynnistysluokka.
 * Euro Truck Simulator -ajopäiväkirja: käyttäjä kirjaa ajamansa reitit,
 * rahdit, polttoaineen ja tulot sekä näkee niistä tilastoja.
 */
@SpringBootApplication
public class AjopaivakirjaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AjopaivakirjaApplication.class, args);
    }
}
