package com.cuisinecruise.backend.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "obavestenje_prijave")
public class ObavestenjePrijave {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prijava_id", nullable = false)
    private Long prijavaId;

    @Column(name = "korisnik_id", nullable = false, length = 36)
    private String korisnikId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPrijave status;

    @Column(name = "poruka", nullable = false, columnDefinition = "TEXT")
    private String poruka;

    @Column(name = "datum_kreiranja", nullable = false)
    private OffsetDateTime datumKreiranja;

    protected ObavestenjePrijave() {}

    public ObavestenjePrijave(Long prijavaId, String korisnikId,
                              StatusPrijave status, String poruka) {
        this.prijavaId = prijavaId;
        this.korisnikId = korisnikId;
        this.status = status;
        this.poruka = poruka;
        this.datumKreiranja = OffsetDateTime.now(ZoneOffset.UTC);
    }
    public Long getId() { return id; }
    public Long getPrijavaId() { return prijavaId; }
    public String getKorisnikId() { return korisnikId; }
    public StatusPrijave getStatus() { return status; }
    public String getPoruka() { return poruka; }
    public OffsetDateTime getDatumKreiranja() { return datumKreiranja; }
}
