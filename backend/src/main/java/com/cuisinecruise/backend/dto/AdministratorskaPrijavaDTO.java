package com.cuisinecruise.backend.dto;

import com.cuisinecruise.backend.model.StatusPrijave;
import com.cuisinecruise.backend.model.TipPrijavljenogSadrzaja;
import java.time.OffsetDateTime;

public record AdministratorskaPrijavaDTO(
        Long id, TipPrijavljenogSadrzaja tipSadrzaja, Long sadrzajId,
        String razlog, String podnosilac, OffsetDateTime datumPodnosenja,
        StatusPrijave status, String razlogOdbijanja, OffsetDateTime datumObrade,
        boolean sadrzajUklonjen, String naslov, String pregled,
        String fotografijaUrl, Long receptId
) {}
