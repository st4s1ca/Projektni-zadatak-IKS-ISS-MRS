package com.cuisinecruise.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "komentar_recepta")
public class KomentarRecepta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recept_id", nullable = false)
    private Long receptId;

    @Column(name = "korisnik_id", nullable = false, length = 36)
    private String korisnikId;

    @Column(name = "roditelj_id")
    private Long roditeljId;

    @Column(name = "tekst", columnDefinition = "TEXT", nullable = false)
    private String tekst;

    @Column(name = "datum_kreiranja", nullable = false)
    private OffsetDateTime datumKreiranja;

    @Column(name = "datum_izmene")
    private OffsetDateTime datumIzmene;

    @Column(name = "obrisan", nullable = false)
    private boolean obrisan;

    protected KomentarRecepta() {}

    public KomentarRecepta(Long receptId, String korisnikId, Long roditeljId, String tekst) {
        this.receptId = receptId;
        this.korisnikId = korisnikId;
        this.roditeljId = roditeljId;
        this.tekst = tekst;
        this.datumKreiranja = OffsetDateTime.now(java.time.ZoneOffset.UTC);
    }

    public Long getId() { return id; }
    public Long getReceptId() { return receptId; }
    public String getKorisnikId() { return korisnikId; }
    public Long getRoditeljId() { return roditeljId; }
    public String getTekst() { return tekst; }
    public OffsetDateTime getDatumKreiranja() { return datumKreiranja; }
    public OffsetDateTime getDatumIzmene() { return datumIzmene; }
    public boolean isObrisan() { return obrisan; }

    public void izmeniTekst(String tekst) {
        this.tekst = tekst;
        this.datumIzmene = OffsetDateTime.now(java.time.ZoneOffset.UTC);
    }

    public void obrisi() {
        this.obrisan = true;
        this.tekst = "";
        this.datumIzmene = OffsetDateTime.now(java.time.ZoneOffset.UTC);
    }
}
