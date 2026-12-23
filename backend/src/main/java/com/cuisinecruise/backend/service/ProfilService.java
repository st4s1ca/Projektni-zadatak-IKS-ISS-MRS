
package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.IzmenaProfilaDTO;
import com.cuisinecruise.backend.dto.ProfilDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.model.Profil;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.ProfilRepository;
import com.cuisinecruise.backend.repository.ReceptRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProfilService {

    @Autowired
    private KorisnikRepository korisnikRepository;

    @Autowired
    private ProfilRepository profilRepository;

    @Autowired
    private ReceptRepository receptRepository;

    @Value("${app.upload.profiles-dir:uploads/profiles}")
    private String direktorijumSlika;

    @Value("${app.public-base-url:http://localhost:8080}")
    private String osnovnaAdresa;

    public Optional<ProfilDTO> getById(String korisnikId) {

        Optional<Korisnik> korisnik =
                korisnikRepository.findById(korisnikId);

        Optional<Profil> profil =
                profilRepository.findById(korisnikId);

        if (korisnik.isEmpty() || profil.isEmpty()) {
            return Optional.empty();
        }

        long brojRecepata =
                receptRepository.countByAutorIdAndModerisanFalse(korisnikId);

        ProfilDTO dto = new ProfilDTO(
                korisnik.get().getId(),
                korisnik.get().getKorisnickoIme(),
                profil.get().getFotografija(),
                profil.get().getRegion(),
                profil.get().getBiografija(),
                brojRecepata
        );

        return Optional.of(dto);
    }

    @Transactional
    public Optional<ProfilDTO> izmeniProfil(
            String korisnikId,
            IzmenaProfilaDTO izmena) {

        Optional<Profil> pronadjeniProfil =
                profilRepository.findById(korisnikId);

        if (pronadjeniProfil.isEmpty()) {
            return Optional.empty();
        }

        if (izmena == null) {
            throw new IllegalArgumentException(
                    "Podaci za izmenu nisu poslati."
            );
        }

        String region = izmena.getRegion();
        String biografija = izmena.getBiografija();

        if (region != null && region.length() > 100) {
            throw new IllegalArgumentException(
                    "Region ne sme imati vise od 100 karaktera."
            );
        }

        if (biografija != null && biografija.length() > 2000) {
            throw new IllegalArgumentException(
                    "Biografija ne sme imati vise od 2000 karaktera."
            );
        }

        Profil profil = pronadjeniProfil.get();

        profil.setRegion(region);
        profil.setBiografija(biografija);

        profilRepository.save(profil);

        return getById(korisnikId);
    }

    @Transactional
    public Optional<ProfilDTO> sacuvajFotografiju(
            String korisnikId,
            MultipartFile fotografija) throws IOException {

        if (fotografija == null || fotografija.isEmpty()) {
            throw new IllegalArgumentException(
                    "Fotografija nije poslata."
            );
        }

        if (fotografija.getSize() > 2 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Fotografija ne sme biti veca od 2 MB."
            );
        }

        String ekstenzija = proveriTipFotografije(fotografija);

        Optional<Profil> pronadjeniProfil =
                profilRepository.findById(korisnikId);

        if (pronadjeniProfil.isEmpty()) {
            return Optional.empty();
        }

        Path direktorijum = Path.of(direktorijumSlika)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(direktorijum);

        String imeFajla = UUID.randomUUID() + ekstenzija;

        Path putanja = direktorijum.resolve(imeFajla);

        try (InputStream ulaz = fotografija.getInputStream()) {
            Files.copy(ulaz, putanja);
        }

        String baza = osnovnaAdresa.endsWith("/")
                ? osnovnaAdresa.substring(0, osnovnaAdresa.length() - 1)
                : osnovnaAdresa;

        String url = baza + "/uploads/profiles/" + imeFajla;

        Profil profil = pronadjeniProfil.get();

        profil.setFotografija(url);

        try {
            profilRepository.save(profil);
        } catch (RuntimeException e) {
            Files.deleteIfExists(putanja);
            throw e;
        }

        return getById(korisnikId);
    }

    private String proveriTipFotografije(
            MultipartFile fotografija) throws IOException {

        byte[] zaglavlje;

        try (InputStream ulaz = fotografija.getInputStream()) {
            zaglavlje = ulaz.readNBytes(8);
        }

        boolean png = zaglavlje.length >= 8
                && (zaglavlje[0] & 0xFF) == 0x89
                && zaglavlje[1] == 0x50
                && zaglavlje[2] == 0x4E
                && zaglavlje[3] == 0x47
                && zaglavlje[4] == 0x0D
                && zaglavlje[5] == 0x0A
                && zaglavlje[6] == 0x1A
                && zaglavlje[7] == 0x0A;

        boolean jpeg = zaglavlje.length >= 3
                && (zaglavlje[0] & 0xFF) == 0xFF
                && (zaglavlje[1] & 0xFF) == 0xD8
                && (zaglavlje[2] & 0xFF) == 0xFF;

        String tip = fotografija.getContentType();

        if (png && "image/png".equals(tip)) {
            return ".png";
        }

        if (jpeg && "image/jpeg".equals(tip)) {
            return ".jpg";
        }

        throw new IllegalArgumentException(
                "Dozvoljene su samo JPG i PNG fotografije."
        );
    }
}
