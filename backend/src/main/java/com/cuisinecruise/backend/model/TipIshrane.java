package com.cuisinecruise.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tip_ishrane")
public class TipIshrane {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String naziv;

    public TipIshrane() {
    }

    public TipIshrane(String naziv) {
        this.naziv = naziv;
    }

    public Long getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }
}