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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * O perfil dev exige login só em /users e /me, com usuários fixos. O prd exige o login da API em todos os endereços,
 * menos na tela de login e na verificação de saúde. O login de visitante só consulta os usuários.
 * Sem nenhum desses perfis, vale o padrão do Spring Security, que também bloqueia tudo.
 */
@Configuration
public class SecurityConfig {

    public static final String EDITOR = "API";
    private static final String VIEWER = "VIEWER";
    private static final int MIN_PASSWORD_LENGTH = 12;

    @Bean
    @Profile("dev & !prd")
    SecurityFilterChain devSecurity(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/users/**", "/me").hasAnyRole(EDITOR, VIEWER)
                        .requestMatchers("/users/**").hasRole(EDITOR)
                        .anyRequest().permitAll())
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                // O console do H2 usa frames
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .build();
    }

    // Logins fixos, só para desenvolver no computador
    @Bean
    @Profile("dev & !prd")
    UserDetailsService devUsers() {
        return new InMemoryUserDetailsManager(user("dev", "dev", EDITOR), user("visitante", "visitante", VIEWER));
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
                        .requestMatchers(HttpMethod.GET, "/users/**", "/me").hasAnyRole(EDITOR, VIEWER)
                        .anyRequest().hasRole(EDITOR))
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sem sessão nem formulários: a API só aceita JSON
                .csrf(csrf -> csrf.disable())
                .build();
    }

    // Sem API_USER e API_PASSWORD, a aplicação não sobe. O visitante é opcional
    @Bean
    @Profile("prd")
    UserDetailsService apiUsers(@Value("${API_USER}") String username, @Value("${API_PASSWORD}") String password,
                                @Value("${API_VIEWER_USER:}") String viewer,
                                @Value("${API_VIEWER_PASSWORD:}") String viewerPassword) {
        requireCredentials("API_USER", username, "API_PASSWORD", password);
        var users = new InMemoryUserDetailsManager(user(username, password, EDITOR));
        if (!viewer.isBlank() || !viewerPassword.isBlank()) {
            requireCredentials("API_VIEWER_USER", viewer, "API_VIEWER_PASSWORD", viewerPassword);
            if (viewer.equalsIgnoreCase(username) || viewerPassword.equals(password)) {
                throw new IllegalStateException("O visitante precisa de usuário e senha diferentes do login da API.");
            }
            users.createUser(user(viewer, viewerPassword, VIEWER));
        }
        return users;
    }

    private static void requireCredentials(String userVariable, String username, String passwordVariable, String password) {
        if (username.isBlank() || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException("Defina " + userVariable + " e " + passwordVariable
                    + ", com uma senha de pelo menos " + MIN_PASSWORD_LENGTH + " caracteres.");
        }
    }

    private static UserDetails user(String username, String password, String role) {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return User.withUsername(username).password(encoder.encode(password)).roles(role).build();
    }
}
