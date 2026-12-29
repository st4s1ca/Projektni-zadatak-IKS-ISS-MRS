package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.KorisnickaNamirnicaZahtevDTO;
import com.cuisinecruise.backend.model.*;
import com.cuisinecruise.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KorisnickaNamirnicaServiceTest {
    @Mock KorisnickaNamirnicaRepository stavke;
    @Mock NamirnicaRepository katalog;
    @Mock KorisnikRepository korisnici;
    @Mock NotifikacijaRepository notifikacije;
    @InjectMocks KorisnickaNamirnicaService service;

    private final Principal ana = () -> "ana";
    private Namirnica namirnica;

    @BeforeEach
    void setup() {
        namirnica = mock(Namirnica.class);
        lenient().when(namirnica.getId()).thenReturn(10L);
        lenient().when(namirnica.getNaziv()).thenReturn("Milk");
        lenient().when(namirnica.getJedinicaMere()).thenReturn(JedinicaMere.MILILITAR);
        lenient().when(namirnica.getTip()).thenReturn(TipNamirnice.BRENDIRANA);
        lenient().when(korisnici.findByKorisnickoIme("ana"))
                .thenReturn(Optional.of(new Korisnik("ana-id", "ana", "ana@test.local", "hash", false, true)));
        lenient().when(katalog.findById(10L)).thenReturn(Optional.of(namirnica));
        lenient().when(stavke.save(any(KorisnickaNamirnica.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void pregledSadrziSamoSopstveneNamirnice() {
        when(stavke.findByKorisnikIdOrderByIdDesc("ana-id")).thenReturn(List.of());
        assertTrue(service.moje(ana).isEmpty());
        verify(stavke).findByKorisnikIdOrderByIdDesc("ana-id");
    }

    @Test
    void kolicinaMozeDaBudeIzostavljenaZaBiloKojuNamirnicu() {
        var dto = service.dodaj(new KorisnickaNamirnicaZahtevDTO(10L, " Brand  ", null, null, null), ana);
        assertEquals("Brand", dto.brend());
        assertNull(dto.kolicina());
        assertNull(dto.jedinica());
        verify(notifikacije, never()).save(any());
    }

    @Test
    void odbijaJedinicuKojuNamirnicaNePodrzava() {
        var zahtev = new KorisnickaNamirnicaZahtevDTO(10L, null,
                new BigDecimal("2"), JedinicaMere.KILOGRAM, null);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.dodaj(zahtev, ana));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(stavke, never()).save(any());
    }

    @Test
    void neDozvoljavaIzmenuTudjeNamirnice() {
        when(stavke.findByIdAndKorisnikId(5L, "ana-id")).thenReturn(Optional.empty());
        var zahtev = new KorisnickaNamirnicaZahtevDTO(10L, null, null, null, null);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.izmeni(5L, zahtev, ana));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void neDozvoljavaBrisanjeTudjeNamirnice() {
        when(stavke.findByIdAndKorisnikId(5L, "ana-id")).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.obrisi(5L, ana));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(stavke, never()).delete(any());
    }

    @Test
    void odbijaNeprijavljenogKorisnika() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.moje(null));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void podsetnikSeKreiraJednomIObelezavaKaoSistemski() {
        LocalDate rok = LocalDate.now(ZoneId.of("Europe/Belgrade")).plusDays(7);
        var zahtev = new KorisnickaNamirnicaZahtevDTO(10L, "Acme", BigDecimal.valueOf(500),
                JedinicaMere.MILILITAR, rok);
        service.dodaj(zahtev, ana);
        var captured = org.mockito.ArgumentCaptor.forClass(Notifikacija.class);
        verify(notifikacije, times(1)).save(captured.capture());
        assertTrue(captured.getValue().isSistemska());
        assertEquals("ana-id", captured.getValue().getPrimalacId());
        assertTrue(captured.getValue().getPoruka().contains("Acme"));
    }

    @Test
    void uredjivanjeSaIstimRokomNeSaljeDrugiPodsetnik() {
        LocalDate rok = LocalDate.now(ZoneId.of("Europe/Belgrade")).plusDays(7);
        var stavka = new KorisnickaNamirnica();
        stavka.setKorisnikId("ana-id");
        stavka.setNamirnica(namirnica);
        stavka.setDatumIsteka(rok);
        stavka.setObavestenoZaRok(rok);
        when(stavke.findByIdAndKorisnikId(1L, "ana-id")).thenReturn(Optional.of(stavka));
        service.izmeni(1L, new KorisnickaNamirnicaZahtevDTO(10L, null, null, null, rok), ana);
        verify(notifikacije, never()).save(any());
    }

    @Test
    void nemaObavestenjaZaRokUdaljenViseOdSedamDana() {
        LocalDate rok = LocalDate.now(ZoneId.of("Europe/Belgrade")).plusDays(9);
        service.dodaj(new KorisnickaNamirnicaZahtevDTO(10L, null, null, null, rok), ana);
        verify(notifikacije, never()).save(any());
    }
}
