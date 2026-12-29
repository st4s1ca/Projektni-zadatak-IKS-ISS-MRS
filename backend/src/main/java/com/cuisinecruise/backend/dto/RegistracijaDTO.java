package com.cuisinecruise.backend.dto;

public record RegistracijaDTO(
        String korisnickoIme,
        String email,
        String lozinka,
        String potvrdaLozinke
) {
}
