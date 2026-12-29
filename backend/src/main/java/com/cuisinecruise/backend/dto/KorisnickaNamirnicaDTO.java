package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.JedinicaMere;
import com.cuisinecruise.backend.model.TipNamirnice;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record KorisnickaNamirnicaDTO(
        Long id,
        Long namirnicaId,
        String naziv,
        TipNamirnice tip,
        boolean kolicinaOpciona,
        List<JedinicaMere> dozvoljeneJedinice,
        String brend,
        BigDecimal kolicina,
        JedinicaMere jedinica,
        LocalDate datumIsteka
) {}
