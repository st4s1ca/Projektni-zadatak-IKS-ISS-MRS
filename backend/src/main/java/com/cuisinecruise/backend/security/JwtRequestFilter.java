
package com.cuisinecruise.backend.security;

import com.auth0.jwt.exceptions.JWTVerificationException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization =
                request.getHeader("Authorization");

        if (authorization != null
                && authorization.startsWith("Bearer ")) {

            String token = authorization.substring(7).trim();

            if (!token.isEmpty()
                    && SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                try {
                    String korisnickoIme =
                            jwtTokenUtil.proveriToken(token);

                    if (korisnickoIme != null
                            && !korisnickoIme.isBlank()) {

                        UserDetails korisnik =
                                userDetailsService.loadUserByUsername(
                                        korisnickoIme
                                );

                        if (korisnik.isEnabled()
                                && korisnik.isAccountNonLocked()
                                && korisnik.isAccountNonExpired()
                                && korisnik.isCredentialsNonExpired()) {

                            UsernamePasswordAuthenticationToken autentifikacija =
                                    new UsernamePasswordAuthenticationToken(
                                            korisnik,
                                            null,
                                            korisnik.getAuthorities()
                                    );

                            autentifikacija.setDetails(
                                    new WebAuthenticationDetailsSource()
                                            .buildDetails(request)
                            );

                            SecurityContextHolder.getContext()
                                    .setAuthentication(autentifikacija);
                        }
                    }

                } catch (JWTVerificationException
                         | UsernameNotFoundException e) {

                    SecurityContextHolder.clearContext();
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
