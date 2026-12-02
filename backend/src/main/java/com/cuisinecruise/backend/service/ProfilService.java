
package com.cuisinecruise.backend.service;

import com.cuisinecruise.backend.dto.ProfilDTO;
import com.cuisinecruise.backend.model.Korisnik;
import com.cuisinecruise.backend.model.Profil;
import com.cuisinecruise.backend.repository.KorisnikRepository;
import com.cuisinecruise.backend.repository.ProfilRepository;
import com.cuisinecruise.backend.repository.ReceptRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProfilService {
    @Autowired
    private KorisnikRepository korisnikRepository;
    @Autowired
    private ProfilRepository profilRepository;
    @Autowired
    private ReceptRepository receptRepository;


    public Optional<ProfilDTO> getById(String korisnikId) {

        Optional<Korisnik> korisnik =
                korisnikRepository.findById(korisnikId);

        Optional<Profil> profil =
                profilRepository.findById(korisnikId);

        if (korisnik.isEmpty() || profil.isEmpty()) {
            return Optional.empty();
        }

        long brojRecepata =
                receptRepository.countByAutorId(korisnikId);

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
}
