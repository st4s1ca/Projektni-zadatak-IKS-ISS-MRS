
package com.cuisinecruise.backend.config;

import com.cuisinecruise.backend.security.JwtRequestFilter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtRequestFilter jwtRequestFilter) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Dozvoli internu obradu gresaka
                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        // CORS zahtevi
                        .requestMatchers(
                                HttpMethod.OPTIONS, "/**"
                        ).permitAll()

                        // Prijava, registracija, aktivacija i resetovanje lozinke
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login",
                                "/api/auth/availability",
                                "/api/auth/register",
                                "/api/auth/activate",
                                "/api/auth/forgot-password",
                                "/api/auth/reset-password"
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
                                "/uploads/profiles/**",
                                "/uploads/comments/**",
                                "/uploads/recipes/**"
                        ).permitAll()

                        // Provera rada aplikacije
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/health"
                        ).permitAll()

                        // Ucitavanje tipova recepata za prijavljene korisnike
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/admin/dish-types",
                                "/api/admin/meal-types",
                                "/api/admin/diet-types"
                        ).authenticated()

                        // Administratorski endpointi
                        .requestMatchers(
                                "/api/admin/**"
                        ).hasRole("ADMIN")

                        // Izmena sopstvenog profila
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/profiles/me"
                        ).authenticated()

                        // Promena profilne fotografije
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/profiles/me/photo"
                        ).authenticated()

                        // Ostali zahtevi
                        .anyRequest().authenticated()
                )

                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)

                .exceptionHandling(exception -> exception

                        // Korisnik nije prijavljen: 401
                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        response.setStatus(
                                                HttpServletResponse.SC_UNAUTHORIZED
                                        )
                        )

                        // Korisnik je prijavljen, ali nema dozvolu: 403
                        .accessDeniedHandler(
                                (request, response, accessDeniedException) ->
                                        response.setStatus(
                                                HttpServletResponse.SC_FORBIDDEN
                                        )
                        )
                )

                .addFilterBefore(
                        jwtRequestFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public FilterRegistrationBean<JwtRequestFilter> jwtFilterRegistration(
            JwtRequestFilter jwtRequestFilter) {

        FilterRegistrationBean<JwtRequestFilter> registration =
                new FilterRegistrationBean<>(jwtRequestFilter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        config.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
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
