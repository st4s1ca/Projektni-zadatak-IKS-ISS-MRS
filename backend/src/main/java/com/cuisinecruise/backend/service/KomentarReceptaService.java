package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.FotografijaKomentaraDTO;
import com.cuisinecruise.backend.dto.KomentarReceptaDTO;
import com.cuisinecruise.backend.model.FotografijaKomentara;
import com.cuisinecruise.backend.model.KomentarRecepta;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.repository.FotografijaKomentaraRepository;
import com.cuisinecruise.backend.repository.KomentarReceptaRepository;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.ReceptRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class KomentarReceptaService {
    private final KomentarReceptaRepository komentarRepository;
    private final FotografijaKomentaraRepository fotoRepository;
    private final KorisnikRepository korisnikRepository;
    private final ReceptRepository receptRepository;
    private final KomentarFotoStorage fotoStorage;

    public KomentarReceptaService(KomentarReceptaRepository komentarRepository,
                                 FotografijaKomentaraRepository fotoRepository,
                                 KorisnikRepository korisnikRepository,
                                 ReceptRepository receptRepository,
                                 KomentarFotoStorage fotoStorage) {
        this.komentarRepository = komentarRepository;
        this.fotoRepository = fotoRepository;
        this.korisnikRepository = korisnikRepository;
        this.receptRepository = receptRepository;
        this.fotoStorage = fotoStorage;
    }

    @Transactional(readOnly = true)
    public List<KomentarReceptaDTO> listaj(Long receptId, String sort) {
        proveriRecept(receptId);
        if (!"newest".equals(sort) && !"oldest".equals(sort)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Sort mora biti newest ili oldest.");
        }

        List<KomentarRecepta> all = komentarRepository
                .findByReceptIdOrderByDatumKreiranjaAscIdAsc(receptId);
        if (all.isEmpty()) return List.of();

        Set<String> userIds = all.stream().map(KomentarRecepta::getKorisnikId)
                .collect(Collectors.toSet());
        Map<String, String> usernames = korisnikRepository.findAllById(userIds)
                .stream().collect(Collectors.toMap(Korisnik::getId, Korisnik::getKorisnickoIme));

        List<Long> ids = all.stream().map(KomentarRecepta::getId).toList();
        Map<Long, List<FotografijaKomentaraDTO>> photos = new HashMap<>();
        for (FotografijaKomentara photo : fotoRepository.findByKomentarIdIn(ids)) {
            photos.computeIfAbsent(photo.getKomentarId(), ignored -> new ArrayList<>())
                    .add(new FotografijaKomentaraDTO(photo.getId(), photo.getUrl()));
        }
        photos.values().forEach(list -> list.sort(Comparator.comparing(FotografijaKomentaraDTO::id)));

        Map<Long, List<KomentarRecepta>> children = new HashMap<>();
        Set<Long> existingIds = all.stream().map(KomentarRecepta::getId).collect(Collectors.toSet());
        List<KomentarRecepta> roots = new ArrayList<>();
        for (KomentarRecepta c : all) {
            if (c.getRoditeljId() == null || !existingIds.contains(c.getRoditeljId())) {
                roots.add(c);
            } else {
                children.computeIfAbsent(c.getRoditeljId(), ignored -> new ArrayList<>()).add(c);
            }
        }

        Comparator<KomentarRecepta> order = Comparator.comparing(KomentarRecepta::getDatumKreiranja)
                .thenComparing(KomentarRecepta::getId);
        if ("newest".equals(sort)) order = order.reversed();
        roots.sort(order);
        for (List<KomentarRecepta> replies : children.values()) replies.sort(order);

        List<KomentarReceptaDTO> result = new ArrayList<>();
        for (KomentarRecepta root : roots) {
            KomentarReceptaDTO dto = toDTO(root, usernames, photos, children);
            if (prikazi(dto)) result.add(dto);
        }
        return result;
    }

    private KomentarReceptaDTO toDTO(KomentarRecepta c,
                                    Map<String, String> users,
                                    Map<Long, List<FotografijaKomentaraDTO>> photos,
                                    Map<Long, List<KomentarRecepta>> children) {
        List<KomentarReceptaDTO> replies = new ArrayList<>();
        for (KomentarRecepta reply : children.getOrDefault(c.getId(), List.of())) {
            KomentarReceptaDTO dto = toDTO(reply, users, photos, children);
            if (prikazi(dto)) replies.add(dto);
        }
        return new KomentarReceptaDTO(
                c.getId(), c.getRoditeljId(), c.getKorisnikId(),
                users.getOrDefault(c.getKorisnikId(), "Unknown user"),
                c.isObrisan() ? "" : c.getTekst(),
                c.getDatumKreiranja(), c.getDatumIzmene(), c.isObrisan(),
                c.isObrisan() ? List.of() : photos.getOrDefault(c.getId(), List.of()),
                replies
        );
    }

    private boolean prikazi(KomentarReceptaDTO dto) {
        // Obrisani komentari bez odgovora nestaju iz prikaza;
        // obrisani roditelji ostaju samo radi hijerarhije svojih odgovora.
        return !dto.obrisan() || !dto.odgovori().isEmpty();
    }

    @Transactional
    public void dodaj(Long receptId, String tekst, Long roditeljId,
                      List<MultipartFile> files, Principal principal) {
        proveriRecept(receptId);
        Korisnik autor = prijavljeniKorisnik(principal);
        String validText = validirajTekst(tekst);
        fotoStorage.proveriListu(files, 0);
        if (roditeljId != null) {
            KomentarRecepta roditelj = komentarRepository.findById(roditeljId)
                    .orElseThrow(() -> notFound("Komentar za odgovor nije pronadjen."));
            if (!Objects.equals(roditelj.getReceptId(), receptId) || roditelj.isObrisan()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Ne mozete odgovoriti na taj komentar.");
            }
        }
        KomentarRecepta novi = komentarRepository.saveAndFlush(
                new KomentarRecepta(receptId, autor.getId(), roditeljId, validText));
        dodajFotografije(novi.getId(), files);
    }

    @Transactional
    public void izmeni(Long receptId, Long komentarId, String tekst,
                       List<MultipartFile> files, Principal principal) {
        KomentarRecepta komentar = proveriVlasnistvo(receptId, komentarId, principal);
        String validText = validirajTekst(tekst);
        fotoStorage.proveriListu(files, fotoRepository.countByKomentarId(komentarId));
        komentar.izmeniTekst(validText);
        komentarRepository.save(komentar);
        dodajFotografije(komentarId, files);
    }

    @Transactional
    public void obrisi(Long receptId, Long komentarId, Principal principal) {
        KomentarRecepta komentar = proveriVlasnistvo(receptId, komentarId, principal);
        List<FotografijaKomentara> photos = fotoRepository.findByKomentarId(komentarId);
        fotoRepository.deleteAll(photos);
        for (FotografijaKomentara photo : photos) {
            fotoStorage.ukloniPosleUspesnogUpisa(photo.getUrl());
        }
        komentar.obrisi();
        komentarRepository.save(komentar);
        // Komentar ostaje kao placeholder da odgovori ne izgube hijerarhiju.
    }

    @Transactional
    public void ukloniFotografiju(Long receptId, Long komentarId, Long photoId,
                                 Principal principal) {
        proveriVlasnistvo(receptId, komentarId, principal);
        FotografijaKomentara photo = fotoRepository.findByIdAndKomentarId(photoId, komentarId)
                .orElseThrow(() -> notFound("Fotografija nije pronadjena."));
        fotoRepository.delete(photo);
        fotoStorage.ukloniPosleUspesnogUpisa(photo.getUrl());
    }

    private void dodajFotografije(Long komentarId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) return;
        List<String> newlyUploaded = new ArrayList<>();
        try {
            for (MultipartFile f : files) {
                String url = fotoStorage.sacuvaj(f);
                newlyUploaded.add(url);
                if (TransactionSynchronizationManager.isSynchronizationActive()) {
                    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                        @Override public void afterCompletion(int status) {
                            if (status != TransactionSynchronization.STATUS_COMMITTED) fotoStorage.ukloni(url);
                        }
                    });
                }
                fotoRepository.save(new FotografijaKomentara(komentarId, url));
            }
            fotoRepository.flush();
        } catch (RuntimeException e) {
            newlyUploaded.forEach(fotoStorage::ukloni);
            throw e;
        }
    }

    private KomentarRecepta proveriVlasnistvo(Long receptId, Long komentarId,
                                             Principal principal) {
        Korisnik currentUser = prijavljeniKorisnik(principal);
        KomentarRecepta c = komentarRepository.findById(komentarId)
                .orElseThrow(() -> notFound("Komentar nije pronadjen."));
        if (!Objects.equals(c.getReceptId(), receptId) || c.isObrisan()) {
            throw notFound("Komentar nije pronadjen.");
        }
        if (!currentUser.getId().equals(c.getKorisnikId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Mozete menjati samo svoje komentare.");
        }
        return c;
    }

    private Korisnik prijavljeniKorisnik(Principal principal) {
        if (principal == null || "anonymousUser".equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Morate se prijaviti.");
        }
        return korisnikRepository.findByKorisnickoIme(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Korisnik vise ne postoji."));
    }

    private void proveriRecept(Long receptId) {
        if (receptId == null || !receptRepository.existsByIdAndModerisanFalse(receptId)) {
            throw notFound("Recept nije pronadjen.");
        }
    }

    private String validirajTekst(String text) {
        String value = text == null ? "" : text.strip();
        if (value.isEmpty() || value.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Komentar mora imati od 1 do 2000 karaktera.");
        }
        return value;
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
