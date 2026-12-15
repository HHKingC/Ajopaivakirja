package fi.example.ajopaivakirja.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Rekisteröitymislomakkeen tiedot. */
public class RegisterForm {

    @NotBlank(message = "Käyttäjätunnus puuttuu")
    @Size(min = 3, max = 30, message = "Käyttäjätunnuksen pituus on 3-30 merkkiä")
    @Pattern(regexp = "^[A-Za-z0-9_.-]*$", message = "Sallitut merkit: kirjaimet, numerot sekä _ . -")
    private String username;

    // BCrypt käsittelee enintään 72 tavua, siksi yläraja 72
    @Size(min = 8, max = 72, message = "Salasanan pituus on 8-72 merkkiä")
    private String password;

    private String passwordAgain;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPasswordAgain() { return passwordAgain; }
    public void setPasswordAgain(String passwordAgain) { this.passwordAgain = passwordAgain; }
}
