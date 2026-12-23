package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.OdbijanjePrijaveDTO;
import com.cuisinecruise.backend.model.*;
import com.cuisinecruise.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ModeracijaPrijaveServiceTest {
    @Mock PrijavaSadrzajaRepository prijave;
    @Mock KorisnikRepository korisnici;
    @Mock ReceptRepository recepti;
    @Mock KomentarReceptaRepository komentari;
    @Mock FotografijaKomentaraRepository fotografije;
    @Mock ObavestenjePrijaveRepository obavestenja;
    @Mock KomentarFotoStorage fotoStorage;
    @InjectMocks ModeracijaPrijaveService service;
    PrijavaSadrzaja nova;

    @BeforeEach void setup() {
        nova = new PrijavaSadrzaja(TipPrijavljenogSadrzaja.RECEPT, 1L,
                "Neprimeren sadrzaj", "korisnik-1");
        lenient().when(prijave.findZakljucano(2L)).thenReturn(Optional.of(nova));
    }

    @Test void prihvatanjeMenjaStatusISaljeObavestenje() {
        assertEquals(StatusPrijave.PRIHVACENA, service.prihvati(2L).status());
        assertNotNull(nova.getDatumObrade());
        verify(obavestenja).save(any(ObavestenjePrijave.class));
        assertThrows(ResponseStatusException.class, () -> service.prihvati(2L));
    }

    @Test void odbijanjeZahtevaRazlogISaljeObavestenje() {
        assertThrows(ResponseStatusException.class,
                () -> service.odbij(2L, new OdbijanjePrijaveDTO("ne")));
        assertEquals(StatusPrijave.NOVA, nova.getStatus());
        var rezultat = service.odbij(2L, new OdbijanjePrijaveDTO("Narusavanje pravila"));
        assertEquals(StatusPrijave.ODBIJENA, rezultat.status());
        assertEquals("Narusavanje pravila", rezultat.razlogOdbijanja());
        verify(obavestenja).save(any(ObavestenjePrijave.class));
    }

    @Test void povucenaPrijavaNeMozeDaSeObradi() {
        nova.povuci();
        assertThrows(ResponseStatusException.class, () -> service.prihvati(2L));
        verify(obavestenja, never()).save(any());
    }

    @Test void sadrzajMozeDaSeUkloniSamoPoslePrihvatanja() {
        assertThrows(ResponseStatusException.class, () -> service.ukloni(2L));
    }

    @Test void nakonPrihvatanjaReceptSeSakrivaAliNeBriseIzBaze() {
        nova.prihvati();
        Recept recept = new Recept();
        when(recepti.findById(1L)).thenReturn(Optional.of(recept));
        assertTrue(service.ukloni(2L).sadrzajUklonjen());
        assertTrue(recept.isModerisan());
        verify(recepti, never()).delete(any());
    }
}
