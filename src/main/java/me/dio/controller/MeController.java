package me.dio.controller;

import me.dio.config.SecurityConfig;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Informa às telas o que o login em uso pode fazer. Quem bloqueia de verdade é o SecurityConfig. */
@RestController
public class MeController {

    public record Me(boolean canEdit) {
    }

    @GetMapping("/me")
    public Me me(Authentication login) {
        return new Me(login.getAuthorities().stream()
                .anyMatch(authority -> ("ROLE_" + SecurityConfig.EDITOR).equals(authority.getAuthority())));
    }
}
