package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.KreiranjeReceptaDTO.DodatniPodaci;
import com.cuisinecruise.backend.model.Recept;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
public class ReceptMediaStorage {
    private static final long MB = 1024L * 1024;
    private final Path folder;
    private final String prefiks;

    public ReceptMediaStorage(
            @Value("${app.upload.recipes-dir:uploads/recipes}") String direktorijum,
            @Value("${app.public-base-url:http://localhost:8080}") String baza) {
        folder = Path.of(direktorijum).toAbsolutePath().normalize();
        prefiks = baza.replaceAll("/+$", "") + "/uploads/recipes/";
    }

    public record Fajlovi(MultipartFile glavna, List<MultipartFile> fotografije, MultipartFile video) {
        public Fajlovi {
            if (fotografije == null) fotografije = List.of();
        }

        public boolean prazni() {
            return glavna == null && fotografije.isEmpty() && video == null;
        }
    }

    public void azuriraj(Recept recept, DodatniPodaci podaci, Fajlovi fajlovi, String link) {
        if (fajlovi.glavna() != null && podaci.ukloniGlavnu()) {
            throw greska("Nije moguće istovremeno dodati i ukloniti glavnu fotografiju.");
        }
        if ((fajlovi.video() != null && link != null)
                || (podaci.ukloniVideo() && (link != null || fajlovi.video() != null))) {
            throw greska("Izaberite video fajl, link ili uklanjanje videa.");
        }

        if (podaci.ukloniGlavnu() || fajlovi.glavna() != null) {
            ukloniPosleUpisa(recept.getImageUrl());
            recept.setImageUrl(podaci.ukloniGlavnu() ? null : sacuvaj(fajlovi.glavna(), false));
        }
        if (podaci.ukloniVideo() || fajlovi.video() != null || link != null) {
            ukloniPosleUpisa(recept.getVideoUrl());
            recept.setVideoUrl(fajlovi.video() == null ? null : sacuvaj(fajlovi.video(), true));
            recept.setVideoLink(link);
        }
        azurirajGaleriju(recept.getFotografije(), podaci.fotografije(), fajlovi.fotografije());
    }

    private void azurirajGaleriju(List<String> postojece, List<String> raspored, List<MultipartFile> nove) {
        if (raspored == null && nove.isEmpty()) return;
        // Svako null mesto odgovara sledećem priloženom fajlu, ostalo su URL-ovi ovog recepta.
        if (raspored == null || raspored.stream().filter(Objects::isNull).count() != nove.size()) {
            throw greska("Broj priloženih fotografija ne odgovara galeriji.");
        }
        Set<String> uklonjene = new HashSet<>(postojece);
        List<String> galerija = new ArrayList<>();
        int indeks = 0;
        for (String url : raspored) {
            if (url == null) {
                galerija.add(sacuvaj(nove.get(indeks++), false));
            } else if (uklonjene.remove(url)) {
                galerija.add(url);
            } else {
                throw greska("Fotografija ne pripada receptu ili je navedena više puta.");
            }
        }
        if (!postojece.equals(galerija)) {
            postojece.clear();
            postojece.addAll(galerija);
            uklonjene.forEach(this::ukloniPosleUpisa);
        }
    }

    private String sacuvaj(MultipartFile fajl, boolean video) {
        if (fajl.isEmpty() || fajl.getSize() > (video ? 50 : 3) * MB) {
            throw greska(video ? "Video mora imati do 50 MB." : "Fotografija mora imati do 3 MB.");
        }
        try {
            String naziv = UUID.randomUUID() + ekstenzija(fajl, video);
            Files.createDirectories(folder);
            Path putanja = folder.resolve(naziv);
            // I neuspešno čuvanje sastojaka ili baze mora ukloniti nove fajlove.
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status == STATUS_ROLLED_BACK) obrisi(putanja);
                }
            });
            try (InputStream ulaz = fajl.getInputStream()) {
                Files.copy(ulaz, putanja);
            }
            return prefiks + naziv;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Nije moguće sačuvati fajl recepta.", ex);
        }
    }

    private String ekstenzija(MultipartFile fajl, boolean video) throws IOException {
        String tip = fajl.getContentType();
        try (InputStream ulaz = fajl.getInputStream()) {
            byte[] zaglavlje = ulaz.readNBytes(12);
            String potpis = new String(zaglavlje, StandardCharsets.ISO_8859_1);
            if (video) {
                if ("video/mp4".equals(tip) && potpis.startsWith("ftyp", 4)
                        && Set.of("isom", "iso2", "iso4", "iso5", "iso6", "mp41", "mp42", "avc1", "M4V ")
                            .contains(potpis.substring(8))) return ".mp4";
                throw greska("Dozvoljen je MP4 video.");
            }
            if ("image/png".equals(tip) && potpis.startsWith("\u0089PNG\r\n\u001a\n")) return ".png";
            if ("image/jpeg".equals(tip) && potpis.startsWith("\u00ff\u00d8\u00ff")) return ".jpg";
            throw greska("Dozvoljene su JPG i PNG fotografije.");
        }
    }

    public void ukloniPosleUpisa(String url) {
        if (url == null || !url.startsWith(prefiks)) return;
        String naziv = url.substring(prefiks.length());
        if (!naziv.matches("[0-9a-f-]{36}\\.(jpg|png|mp4)")) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() { obrisi(folder.resolve(naziv)); }
        });
    }

    private void obrisi(Path putanja) {
        try {
            Files.deleteIfExists(putanja);
        } catch (IOException ex) {
            System.err.println("Nije moguće ukloniti fajl recepta: " + putanja.getFileName());
        }
    }

    private ResponseStatusException greska(String poruka) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, poruka);
    }
}
