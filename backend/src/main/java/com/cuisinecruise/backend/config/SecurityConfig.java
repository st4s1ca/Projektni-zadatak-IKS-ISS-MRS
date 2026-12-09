
package com.cuisinecruise.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // CORS zahtevi
                        .requestMatchers(
                                HttpMethod.OPTIONS, "/**"
                        ).permitAll()

                        // Javni pregled recepata
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/recipes",
                                "/api/recipes/**"
                        ).permitAll()

                        // Javni pregled profila
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/profiles/**"
                        ).permitAll()

                        // Javni pristup profilnim fotografijama
                        .requestMatchers(
                                HttpMethod.GET,
                                "/uploads/profiles/**"
                        ).permitAll()

                        // Provera rada aplikacije
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/health"
                        ).permitAll()

                        // Izmena sopstvenog profila
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/profiles/me"
                        ).authenticated()

                        // Otpremanje profilne fotografije
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/profiles/me/photo"
                        ).authenticated()

                        // Ostali zahtevi zahtevaju autentifikaciju
                        .anyRequest().authenticated()
                )

                // Privremena autentifikacija za testiranje T1
                .httpBasic(Customizer.withDefaults())

                // Ne koristimo HTML login formu
                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        config.setAllowedMethods(
                List.of("GET", "POST", "PUT", "OPTIONS")
        );

        config.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
