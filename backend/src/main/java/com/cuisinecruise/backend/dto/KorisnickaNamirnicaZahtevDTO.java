package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.JedinicaMere;
import java.math.BigDecimal;
import java.time.LocalDate;

public record KorisnickaNamirnicaZahtevDTO(
        Long namirnicaId,
        String brend,
        BigDecimal kolicina,
        JedinicaMere jedinica,
        LocalDate datumIsteka
) {}
