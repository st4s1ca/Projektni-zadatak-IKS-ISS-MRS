package com.cuisinecruise.backend.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "sastojak_recepta")
public class SastojakRecepta {

    @EmbeddedId
    private SastojakReceptaId id;

    @MapsId("receptId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recept_id")
    private Recept recept;

    @MapsId("namirnicaId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "namirnica_id")
    private Namirnica namirnica;

    @Column(precision = 10, scale = 2)
    private BigDecimal kolicina;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private JedinicaMere jedinica;

    protected SastojakRecepta() {
    }

    public SastojakRecepta(Recept recept, Namirnica namirnica,
                           BigDecimal kolicina, JedinicaMere jedinica) {
        this.id = new SastojakReceptaId(recept.getId(), namirnica.getId());
        this.recept = recept;
        this.namirnica = namirnica;
        izmeniMeru(kolicina, jedinica);
    }

    public void izmeniMeru(BigDecimal kolicina, JedinicaMere jedinica) {
        this.kolicina = kolicina;
        this.jedinica = jedinica;
    }

    public Namirnica getNamirnica() {
        return namirnica;
    }

    public BigDecimal getKolicina() {
        return kolicina;
    }

    public JedinicaMere getJedinica() {
        return jedinica;
    }
}
