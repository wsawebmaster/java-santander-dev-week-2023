package me.dio.config;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * O perfil dev exige login só em /users, com o usuário e a senha "dev". O prd exige o login da API em todos os
 * endereços, menos na tela de login e na verificação de saúde.
 * Sem nenhum desses perfis, vale o padrão do Spring Security, que também bloqueia tudo.
 */
@Configuration
public class SecurityConfig {

    private static final int MIN_PASSWORD_LENGTH = 12;

    @Bean
    @Profile("dev & !prd")
    SecurityFilterChain devSecurity(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/users/**").authenticated()
                        .anyRequest().permitAll())
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                // O console do H2 usa frames
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .build();
    }

    // Login fixo, só para desenvolver no computador
    @Bean
    @Profile("dev & !prd")
    UserDetailsService devUser() {
        return inMemoryUser("dev", "dev");
    }

    @Bean
    @Profile("prd")
    SecurityFilterChain prdSecurity(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // A Railway verifica a saúde da aplicação sem login
                        .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()
                        // Arquivos das telas: não contêm dados, e os dados continuam exigindo login
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/favicon.svg", "/assets/**").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sem sessão nem formulários: a API só aceita JSON
                .csrf(csrf -> csrf.disable())
                .build();
    }

    // @Value impede a aplicação de subir se as variáveis não existirem
    @Bean
    @Profile("prd")
    UserDetailsService apiUser(@Value("${API_USER}") String username, @Value("${API_PASSWORD}") String password) {
        if (username.isBlank() || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException("Defina API_USER e uma API_PASSWORD com pelo menos "
                    + MIN_PASSWORD_LENGTH + " caracteres.");
        }
        return inMemoryUser(username, password);
    }

    private static UserDetailsService inMemoryUser(String username, String password) {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return new InMemoryUserDetailsManager(
                User.withUsername(username).password(encoder.encode(password)).roles("API").build());
    }
}
