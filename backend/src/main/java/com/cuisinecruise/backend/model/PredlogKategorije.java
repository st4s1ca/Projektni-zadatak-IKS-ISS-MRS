package com.cuisinecruise.backend.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "predlog_kategorije")
public class PredlogKategorije {

    public enum StatusPredloga {
        NOV,
        PRIHVACEN,
        ODBIJEN,
        REGULISAN
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long predlogId;

    @Column(name = "element", nullable = false)
    private String element;

    @Column(name = "namirnica_id")
    private Long namirnicaId;

    @Column(name = "predlozeni_naziv", nullable = false, length = 100)
    private String predlozeniNaziv;

    @Column(name = "obrazlozenje")
    private String obrazlozenje;

    @Column(name = "podnosilac", nullable = false)
    private String podnosilac;

    @Column(name = "datum", nullable = false)
    private LocalDate datum;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusPredloga status = StatusPredloga.NOV;

    @Column(name = "reseni_naziv")
    private String reseniNaziv;

    public PredlogKategorije() {
    }

    public PredlogKategorije(
            String element,
            String predlozeniNaziv,
            String obrazlozenje,
            String podnosilac) {

        this.element = element;
        this.predlozeniNaziv = predlozeniNaziv;
        this.obrazlozenje = obrazlozenje;
        this.podnosilac = podnosilac;
        this.datum = LocalDate.now();
        this.status = StatusPredloga.NOV;
    }

    public Long getPredlogId() {
        return predlogId;
    }

    public void setPredlogId(Long predlogId) {
        this.predlogId = predlogId;
    }

    public String getElement() {
        return element;
    }

    public void setElement(String element) {
        this.element = element;
    }

    public String getPredlozeniNaziv() {
        return predlozeniNaziv;
    }

    public void setPredlozeniNaziv(String predlozeniNaziv) {
        this.predlozeniNaziv = predlozeniNaziv;
    }

    public String getObrazlozenje() {
        return obrazlozenje;
    }

    public void setObrazlozenje(String obrazlozenje) {
        this.obrazlozenje = obrazlozenje;
    }

    public String getPodnosilac() {
        return podnosilac;
    }

    public void setPodnosilac(String podnosilac) {
        this.podnosilac = podnosilac;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public void setDatum(LocalDate datum) {
        this.datum = datum;
    }

    public StatusPredloga getStatus() {
        return status;
    }

    public void setStatus(StatusPredloga status) {
        this.status = status;
    }

    public String getReseniNaziv() {
        return reseniNaziv;
    }

    public void setReseniNaziv(String reseniNaziv) {
        this.reseniNaziv = reseniNaziv;
    }

    public Long getNamirnicaId() {
        return namirnicaId;
    }

    public void setNamirnicaId(Long namirnicaId) {
        this.namirnicaId = namirnicaId;
    }
}