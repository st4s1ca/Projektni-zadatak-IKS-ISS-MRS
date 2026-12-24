package com.cuisinecruise.backend.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "notifikacija")
public class Notifikacija {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="posiljalac_id", nullable = false, length = 36)
    private String posiljalacId;

    @Column(name="primalac_id", nullable = false, length = 36)
    private String primalacId;

    @Column(nullable = false)
    private String naslov;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String poruka;

    @Column(nullable = false)
    private LocalDateTime datum;

    @Column(nullable = false)
    private Boolean procitana;

    public Notifikacija(){}

    public Notifikacija(String posiljalacId, String primalacId, String naslov, String poruka) {
        this.id = id;
        this.posiljalacId = posiljalacId;
        this.primalacId = primalacId;
        this.naslov = naslov;
        this.poruka = poruka;
        this.datum = LocalDateTime.now();
        this.procitana = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPosiljalacId() {
        return posiljalacId;
    }

    public void setPosiljalacId(String posiljalacId) {
        this.posiljalacId = posiljalacId;
    }

    public String getPrimalacId() {
        return primalacId;
    }

    public void setPrimalacId(String primalacId) {
        this.primalacId = primalacId;
    }

    public String getNaslov() {
        return naslov;
    }

    public void setNaslov(String naslov) {
        this.naslov = naslov;
    }

    public String getPoruka() {
        return poruka;
    }

    public void setPoruka(String poruka) {
        this.poruka = poruka;
    }

    public LocalDateTime getDatum() {
        return datum;
    }

    public void setDatum(LocalDateTime datum) {
        this.datum = datum;
    }

    public Boolean getProcitana() {
        return procitana;
    }

    public void setProcitana(Boolean procitana) {
        this.procitana = procitana;
    }
}
