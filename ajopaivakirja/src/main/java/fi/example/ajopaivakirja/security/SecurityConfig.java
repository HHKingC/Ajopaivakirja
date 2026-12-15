package fi.example.ajopaivakirja.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Tietoturva-asetukset: kirjautuminen lomakkeella (selain) ja HTTP Basic (REST-rajapinta).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Julkiset sivut
                        .requestMatchers("/", "/login", "/register", "/css/**", "/error").permitAll()
                        // Palvelimen tilatieto (käytetään esim. pilvipalvelun health checkissä)
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        // Kaikki muu vaatii kirjautumisen
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/trips", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll())
                // HTTP Basic mahdollistaa REST-rajapinnan käytön esim. curlilla
                .httpBasic(Customizer.withDefaults())
                // REST-rajapinta käyttää Basic-tunnistautumista (ei evästettä), joten CSRF-suoja ohitetaan vain sille.
                // Lomakesivut säilyttävät CSRF-suojan.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                // Kirjautumaton REST-kutsu saa 401 eikä ohjausta kirjautumissivulle
                .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        new AntPathRequestMatcher("/api/**")));
        return http.build();
    }

    /** Salasanat tiivistetään BCryptillä. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
