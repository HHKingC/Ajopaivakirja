package fi.example.ajopaivakirja.model;

import jakarta.persistence.*;

/**
 * Sovelluksen käyttäjä (kuski). Salasana tallennetaan aina BCrypt-tiivisteenä.
 * Taulun nimi on app_user, koska "user" on monessa tietokannassa varattu sana.
 */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** BCrypt-tiiviste, ei koskaan selkokielistä salasanaa. */
    @Column(nullable = false)
    private String password;

    /** Rooli ilman ROLE_-etuliitettä, esim. "USER". */
    @Column(nullable = false)
    private String role = "USER";

    public AppUser() {
    }

    public AppUser(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
