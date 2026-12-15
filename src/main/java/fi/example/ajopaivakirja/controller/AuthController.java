package fi.example.ajopaivakirja.controller;

import fi.example.ajopaivakirja.dto.RegisterForm;
import fi.example.ajopaivakirja.service.AppUserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/** Kirjautumis- ja rekisteröitymissivut. Varsinaisen kirjautumisen hoitaa Spring Security. */
@Controller
public class AuthController {

    private final AppUserService userService;

    public AuthController(AppUserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid RegisterForm form, BindingResult result) {
        // Lisätarkistukset, joita pelkät annotaatiot eivät kata
        if (form.getPassword() != null && !form.getPassword().equals(form.getPasswordAgain())) {
            result.rejectValue("passwordAgain", "mismatch", "Salasanat eivät täsmää");
        }
        if (form.getUsername() != null && userService.usernameTaken(form.getUsername())) {
            result.rejectValue("username", "taken", "Käyttäjätunnus on jo käytössä");
        }
        if (result.hasErrors()) {
            return "register";
        }
        userService.register(form.getUsername(), form.getPassword());
        return "redirect:/login?registered";
    }
}
