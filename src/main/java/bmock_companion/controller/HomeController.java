package bmock_companion.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
public class HomeController {

    @GetMapping("/")
    public String home(Authentication auth) {
        return "Logged in as " + auth.getName() + " with " + auth.getAuthorities();
    }
}