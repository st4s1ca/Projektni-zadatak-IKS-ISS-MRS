package com.cuisinecruise.backend.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "namirnica")
public class Namirnica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150, unique = true)
    private String naziv;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kategorija_id")
    private KategorijaNamirnice kategorija;

    @Enumerated(EnumType.STRING)
    @Column(name = "jedinica_mere", nullable = false, length = 30)
    private JedinicaMere jedinicaMere;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipNamirnice tip;

    @Column(name = "kolicina_opciona", nullable = false)
    private boolean kolicinaOpciona;

    @ManyToMany
    @JoinTable(name = "namirnica_alergen",
            joinColumns = @JoinColumn(name = "namirnica_id"),
            inverseJoinColumns = @JoinColumn(name = "alergen_id"))
    private Set<Alergen> alergeni = new HashSet<>();

    public Long getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public KategorijaNamirnice getKategorija() {
        return kategorija;
    }

    public void setKategorija(KategorijaNamirnice kategorija) {
        this.kategorija = kategorija;
    }

    public JedinicaMere getJedinicaMere() {
        return jedinicaMere;
    }

    public TipNamirnice getTip() {
        return tip;
    }

    public boolean isKolicinaOpciona() {
        return kolicinaOpciona;
    }

    public Set<Alergen> getAlergeni() {
        return alergeni;
    }
}
