package com.cuisinecruise.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "ocena_recepta")
public class OcenaRecepta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recept_id", nullable = false)
    private Long receptId;

    @Column(name = "korisnik_id", nullable = false, length = 36)
    private String korisnikId;

    @Column(nullable = false)
    private Integer ocena;

    @Column(name = "datum_ocenjivanja", nullable = false)
    private LocalDateTime datumOcenjivanja;

    protected OcenaRecepta() {}

    public Long getId() { return id; }
    public Long getReceptId() { return receptId; }
    public String getKorisnikId() { return korisnikId; }
    public Integer getOcena() { return ocena; }
    public LocalDateTime getDatumOcenjivanja() { return datumOcenjivanja; }
}
