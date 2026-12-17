package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.NovaPrijavaSadrzajaDTO;
import com.cuisinecruise.backend.dto.PrijavaSadrzajaDTO;
import com.cuisinecruise.backend.model.FotografijaKomentara;
import com.cuisinecruise.backend.model.KomentarRecepta;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.model.PrijavaSadrzaja;
import com.cuisinecruise.backend.model.StatusPrijave;
import com.cuisinecruise.backend.model.TipPrijavljenogSadrzaja;
import com.cuisinecruise.backend.repository.FotografijaKomentaraRepository;
import com.cuisinecruise.backend.repository.KomentarReceptaRepository;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.PrijavaSadrzajaRepository;
import com.cuisinecruise.backend.repository.ReceptRepository;
import com.cuisinecruise.backend.service.PrijavaSadrzajaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrijavaSadrzajaServiceTest {
    @Mock PrijavaSadrzajaRepository prijave;
    @Mock ReceptRepository recepti;
    @Mock KomentarReceptaRepository komentari;
    @Mock FotografijaKomentaraRepository fotografije;
    @Mock KorisnikRepository korisnici;
    @InjectMocks
    PrijavaSadrzajaService service;

    private final Principal ana = () -> "ana";

    @BeforeEach
    void prijavljeniKorisnik() {
        lenient().when(korisnici.findByKorisnickoIme("ana"))
                .thenReturn(Optional.of(new Korisnik("ana-uuid", "ana", "ana@example.com", "hash", false, true)));
        lenient().when(prijave.save(any(PrijavaSadrzaja.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void receptDobijaAutomatskiStatusIDPodnosiocaIDatum() {
        when(recepti.existsById(1L)).thenReturn(true);
        PrijavaSadrzajaDTO rezultat = service.podnesi(
                new NovaPrijavaSadrzajaDTO(TipPrijavljenogSadrzaja.RECEPT, 1L, "  Los sadrzaj  "), ana);
        assertEquals(StatusPrijave.NOVA, rezultat.status());
        assertEquals("ana-uuid", rezultat.podnosilacId());
        assertEquals("Los sadrzaj", rezultat.razlog());
        assertNotNull(rezultat.datumPodnosenja());
        verify(prijave).save(any(PrijavaSadrzaja.class));
    }

    @Test
    void komentarKojiPostojiMozeDaSePrijavi() {
        when(komentari.findById(15L)).thenReturn(Optional.of(new KomentarRecepta(1L, "marko-uuid", null, "Komentar")));
        PrijavaSadrzajaDTO rezultat = service.podnesi(
                new NovaPrijavaSadrzajaDTO(TipPrijavljenogSadrzaja.KOMENTAR, 15L, "Neprimeren tekst"), ana);
        assertEquals(TipPrijavljenogSadrzaja.KOMENTAR, rezultat.tipSadrzaja());
    }

    @Test
    void fotografijaMoraPostojatiIUPripadajucemKomentaru() {
        when(fotografije.findById(19L))
                .thenReturn(Optional.of(new FotografijaKomentara(15L, "/uploads/comments/example.png")));
        when(komentari.findById(15L))
                .thenReturn(Optional.of(new KomentarRecepta(1L, "marko-uuid", null, "Komentar")));
        PrijavaSadrzajaDTO rezultat = service.podnesi(
                new NovaPrijavaSadrzajaDTO(TipPrijavljenogSadrzaja.FOTOGRAFIJA, 19L, "Neprimerena slika"), ana);
        assertEquals(TipPrijavljenogSadrzaja.FOTOGRAFIJA, rezultat.tipSadrzaja());
    }

    @Test
    void nepostojeciReceptNijeMogucePrijaviti() {
        when(recepti.existsById(123L)).thenReturn(false);
        assertThrows(ResponseStatusException.class, () -> service.podnesi(
                new NovaPrijavaSadrzajaDTO(TipPrijavljenogSadrzaja.RECEPT, 123L, "Razlog prijave"), ana));
        verify(prijave, never()).save(any());
    }

    @Test
    void razlogJeObavezan() {
        assertThrows(ResponseStatusException.class, () -> service.podnesi(
                new NovaPrijavaSadrzajaDTO(TipPrijavljenogSadrzaja.RECEPT, 1L, "ne"), ana));
        verify(prijave, never()).save(any());
    }

    @Test
    void anonimniKorisnikNeMozeDaPrijavi() {
        assertThrows(ResponseStatusException.class, () -> service.podnesi(
                new NovaPrijavaSadrzajaDTO(TipPrijavljenogSadrzaja.RECEPT, 1L, "Razlog prijave"), null));
        verify(prijave, never()).save(any());
    }
}
