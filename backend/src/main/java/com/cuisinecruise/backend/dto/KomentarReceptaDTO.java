package com.cuisinecruise.backend.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record KomentarReceptaDTO(
        Long id,
        Long roditeljId,
        String korisnikId,
        String korisnickoIme,
        String tekst,
        OffsetDateTime datumKreiranja,
        OffsetDateTime datumIzmene,
        boolean obrisan,
        List<FotografijaKomentaraDTO> fotografije,
        List<KomentarReceptaDTO> odgovori
) {}
