package com.cuisinecruise.backend.dto;

import java.time.LocalDateTime;

public class NotifikacijaDTO {

    private Long id;
    private String posiljalacId;
    private String primalacId;
    private String posiljalac;
    private String primalac;
    private String naslov;
    private String poruka;
    private LocalDateTime datum;
    private Boolean procitana;

    public NotifikacijaDTO(){}

    public NotifikacijaDTO(Long id, String posiljalacId, String primalacId, String naslov, String poruka, LocalDateTime datum, Boolean procitana) {
        this.id = id;
        this.posiljalacId = posiljalacId;
        this.primalacId = primalacId;
        this.naslov = naslov;
        this.poruka = poruka;
        this.datum = datum;
        this.procitana = procitana;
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

    public String getPosiljalac() {
        return posiljalac;
    }

    public void setPosiljalac(String posiljalac) {
        this.posiljalac = posiljalac;
    }

    public String getPrimalac() {
        return primalac;
    }

    public void setPrimalac(String primalac) {
        this.primalac = primalac;
    }
}
