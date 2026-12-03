package kz.iitu.springlab.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    /**
     * Rules are checked top to bottom and the first match wins: specific patterns first, and the last line
     * is denyAll(), so an endpoint nobody remembered to secure is closed rather than open.
     */
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, Environment environment) throws Exception {
        http
                .authorizeHttpRequests(auth -> {
                    if (environment.matchesProfiles("perf")) {
                        // Lab 13, task 4: the load test calls /api/slow without credentials (a password check
                        // per request would be measured instead of the threads). Only under the perf profile,
                        // the only profile in which the endpoint exists at all (web.SlowController).
                        auth.requestMatchers(HttpMethod.GET, "/api/slow").permitAll();
                    }
                    auth
                        .requestMatchers("/", "/login", "/css/**", "/error").permitAll()
                        .requestMatchers("/actuator/health").permitAll()                // lab 13
                        .requestMatchers("/actuator/**").hasRole("ADMIN")               // lab 13: /actuator/caches
                        .requestMatchers(HttpMethod.GET, "/books/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/books/**").hasRole("ADMIN")          // create, edit, delete
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/books/*/reviews").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/api/**").hasRole("ADMIN")
                        .anyRequest().denyAll();
                })
                .formLogin(form -> form.permitAll())
                // programs (curl, tests) authenticate with HTTP Basic; CSRF stays on for every POST
                .httpBasic(Customizer.withDefaults())
                .logout(logout -> logout.logoutSuccessUrl("/?logout"));
        return http.build();
    }

    /**
     * Variant 4: Argon2 instead of BCrypt. New hashes are written as "{argon2}$argon2id$...";
     * hashes stored as "{bcrypt}$2a$10$..." are still verified by BCrypt - the {id} prefix chooses the encoder.
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        String idForEncode = "argon2";
        Map<String, PasswordEncoder> encoders = Map.of(
                "argon2", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8(),
                "bcrypt", new BCryptPasswordEncoder());
        return new DelegatingPasswordEncoder(idForEncode, encoders);
    }
}
