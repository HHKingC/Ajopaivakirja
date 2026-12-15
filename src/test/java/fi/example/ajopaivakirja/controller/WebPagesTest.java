package fi.example.ajopaivakirja.controller;

import fi.example.ajopaivakirja.model.AppUser;
import fi.example.ajopaivakirja.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Testaa selainsivut: pääsynhallinta sekä rekisteröityminen. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WebPagesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void homePageIsPublic() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
    }

    @Test
    void tripsPageRedirectsToLoginWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/trips"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(username = "testikuski")
    void tripsPageOpensForLoggedInUser() throws Exception {
        userRepository.save(new AppUser("testikuski", "hash"));
        mockMvc.perform(get("/trips"))
                .andExpect(status().isOk())
                .andExpect(view().name("trips"))
                .andExpect(model().attributeExists("trips", "stats"));
    }

    @Test
    @WithMockUser(username = "testikuski")
    void trucksPageOpensForLoggedInUser() throws Exception {
        userRepository.save(new AppUser("testikuski", "hash"));
        mockMvc.perform(get("/trucks"))
                .andExpect(status().isOk())
                .andExpect(view().name("trucks"))
                .andExpect(model().attributeExists("trucks", "truckStats"));
    }

    @Test
    @WithMockUser(username = "testikuski")
    void truckFormRejectsInvalidColor() throws Exception {
        userRepository.save(new AppUser("testikuski", "hash"));
        mockMvc.perform(post("/trucks").with(csrf())
                        .param("name", "Pekka")
                        .param("odometerKm", "0")
                        .param("color", "punainen"))
                .andExpect(status().isOk())
                .andExpect(view().name("truck-form"))
                .andExpect(model().attributeHasFieldErrors("truckForm", "color"));
    }

    @Test
    void registrationCreatesUserWithHashedPassword() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "uusikuski")
                        .param("password", "salasana123")
                        .param("passwordAgain", "salasana123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        AppUser saved = userRepository.findByUsername("uusikuski").orElseThrow();
        assertNotEquals("salasana123", saved.getPassword());   // ei selkokielisenä
        assertTrue(saved.getPassword().startsWith("$2"));      // BCrypt-tiiviste
    }

    @Test
    void registrationFailsWhenPasswordsDoNotMatch() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "uusikuski")
                        .param("password", "salasana123")
                        .param("passwordAgain", "eri-salasana"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("registerForm", "passwordAgain"));
        assertFalse(userRepository.existsByUsername("uusikuski"));
    }

    @Test
    void registrationRejectsExistingUsername() throws Exception {
        userRepository.save(new AppUser("varattu", "hash"));
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "varattu")
                        .param("password", "salasana123")
                        .param("passwordAgain", "salasana123"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("registerForm", "username"));
    }
}
