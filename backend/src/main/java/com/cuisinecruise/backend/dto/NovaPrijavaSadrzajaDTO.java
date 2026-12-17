package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.TipPrijavljenogSadrzaja;

/** Podnosilac, datum i status se NIKADA ne prihvataju iz zahteva klijenta. */
public record NovaPrijavaSadrzajaDTO(
        TipPrijavljenogSadrzaja tipSadrzaja,
        Long sadrzajId,
        String razlog
) {}
