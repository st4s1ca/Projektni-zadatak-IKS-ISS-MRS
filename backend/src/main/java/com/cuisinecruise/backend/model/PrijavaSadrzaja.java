package com.cuisinecruise.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "prijava_sadrzaja")
public class PrijavaSadrzaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tip_sadrzaja", nullable = false, length = 20)
    private TipPrijavljenogSadrzaja tipSadrzaja;

    @Column(name = "sadrzaj_id", nullable = false)
    private Long sadrzajId;

    @Column(name = "razlog", nullable = false, columnDefinition = "TEXT")
    private String razlog;

    @Column(name = "podnosilac_id", nullable = false, length = 36)
    private String podnosilacId;

    @Column(name = "datum_podnosenja", nullable = false)
    private OffsetDateTime datumPodnosenja;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPrijave status;

    protected PrijavaSadrzaja() {}

    public PrijavaSadrzaja(TipPrijavljenogSadrzaja tipSadrzaja,
                           Long sadrzajId,
                           String razlog,
                           String podnosilacId) {
        this.tipSadrzaja = tipSadrzaja;
        this.sadrzajId = sadrzajId;
        this.razlog = razlog;
        this.podnosilacId = podnosilacId;
        this.datumPodnosenja = OffsetDateTime.now(ZoneOffset.UTC);
        this.status = StatusPrijave.NOVA;
    }

    public void povuci() {
        this.status = StatusPrijave.POVUCENA;
    }

    public Long getId() { return id; }
    public TipPrijavljenogSadrzaja getTipSadrzaja() { return tipSadrzaja; }
    public Long getSadrzajId() { return sadrzajId; }
    public String getRazlog() { return razlog; }
    public String getPodnosilacId() { return podnosilacId; }
    public OffsetDateTime getDatumPodnosenja() { return datumPodnosenja; }
    public StatusPrijave getStatus() { return status; }
}
