package com.cuisinecruise.backend.dto;

public record ReceptPretragaDTO(
        Long id,
        String naziv,
        Integer brojPorcija,
        Integer trajanjePripremeMinuti,
        String regionAutora,
        String imageUrl,
        String korisnickoImeAutora,
        double prosecnaOcena,
        long brojOcena
) {}
