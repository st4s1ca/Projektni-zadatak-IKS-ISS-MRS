package com.cuisinecruise.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name="kategorija_namirnice")
public class KategorijaNamirnice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long kategorijaId;

    @Column(name = "naziv")
    private String nazivKategorije;

    public KategorijaNamirnice(){}

    public KategorijaNamirnice(long id, String nazivKategorije){
        this.kategorijaId = id;
        this.nazivKategorije = nazivKategorije;
    }

    public long getKategorijaId() {
        return kategorijaId;
    }

    public void setKategorijaId(long kategorijaId) {
        this.kategorijaId = kategorijaId;
    }

    public String getNazivKategorije() {
        return nazivKategorije;
    }

    public void setNazivKategorije(String nazivKategorije) {
        this.nazivKategorije = nazivKategorije;
    }
}
