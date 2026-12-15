package fi.example.ajopaivakirja.service;

import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.repository.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Käyttäjien hallinta: rekisteröinti ja käyttäjätietojen haku Spring Securitylle.
 * Toteuttaa UserDetailsService-rajapinnan, jota kirjautuminen käyttää.
 */
@Service
public class AppUserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Spring Security kutsuu tätä kirjautumisen yhteydessä. */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Käyttäjää ei löydy: " + username));
        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole())
                .build();
    }

    /** Luo uuden käyttäjän ja tallentaa salasanan BCrypt-tiivisteenä. */
    public AppUser register(String username, String rawPassword) {
        AppUser user = new AppUser(username, passwordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }

    public boolean usernameTaken(String username) {
        return userRepository.existsByUsername(username);
    }

    /** Hakee kirjautuneen käyttäjän entiteetin käyttäjätunnuksen perusteella. */
    public AppUser getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Käyttäjää ei löydy: " + username));
    }
}
