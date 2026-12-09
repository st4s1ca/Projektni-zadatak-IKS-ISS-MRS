package com.cuisinecruise.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "alergen")
public class Alergen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long alergenId;

    @Column(name = "naziv")
    private String nazivAlergena;

    public Alergen(){}

    public Alergen(String nazivAlergena){
        this.nazivAlergena = nazivAlergena;
    }

    public Alergen(Long alergenId, String nazivAlergena) {
        this.alergenId = alergenId;
        this.nazivAlergena = nazivAlergena;
    }

    public Long getAlergenId() {
        return alergenId;
    }

    public void setAlergenId(Long alergenId) {
        this.alergenId = alergenId;
    }

    public String getNazivAlergena() {
        return nazivAlergena;
    }

    public void setNazivAlergena(String nazivAlergena) {
        this.nazivAlergena = nazivAlergena;
    }
}
