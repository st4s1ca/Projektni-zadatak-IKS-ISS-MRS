package com.cuisinecruise.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "korisnicka_namirnica")
public class KorisnickaNamirnica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "korisnik_id", nullable = false, length = 36)
    private String korisnikId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "namirnica_id", nullable = false)
    private Namirnica namirnica;

    @Column(name = "brend", length = 120)
    private String brend;

    @Column(name = "kolicina", precision = 12, scale = 3)
    private BigDecimal kolicina;

    @Enumerated(EnumType.STRING)
    @Column(name = "jedinica", length = 30)
    private JedinicaMere jedinica;

    @Column(name = "datum_isteka")
    private LocalDate datumIsteka;

    @Column(name = "obavesteno_za_rok")
    private LocalDate obavestenoZaRok;

    public Long getId() { return id; }
    public String getKorisnikId() { return korisnikId; }
    public void setKorisnikId(String korisnikId) { this.korisnikId = korisnikId; }
    public Namirnica getNamirnica() { return namirnica; }
    public void setNamirnica(Namirnica namirnica) { this.namirnica = namirnica; }
    public String getBrend() { return brend; }
    public void setBrend(String brend) { this.brend = brend; }
    public BigDecimal getKolicina() { return kolicina; }
    public void setKolicina(BigDecimal kolicina) { this.kolicina = kolicina; }
    public JedinicaMere getJedinica() { return jedinica; }
    public void setJedinica(JedinicaMere jedinica) { this.jedinica = jedinica; }
    public LocalDate getDatumIsteka() { return datumIsteka; }
    public void setDatumIsteka(LocalDate datumIsteka) { this.datumIsteka = datumIsteka; }
    public LocalDate getObavestenoZaRok() { return obavestenoZaRok; }
    public void setObavestenoZaRok(LocalDate obavestenoZaRok) { this.obavestenoZaRok = obavestenoZaRok; }
}
