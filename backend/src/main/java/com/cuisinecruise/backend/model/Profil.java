
package com.cuisinecruise.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "profil")
public class Profil {

    @Id
    @Column(name = "korisnik_id")
    private String korisnikId;

    @Column(name = "fotografija_url", columnDefinition = "text")
    private String fotografija;

    private String region;

    @Column(columnDefinition = "text")
    private String biografija;

    public Profil() {
    }

    public Profil(String korisnikId, String fotografija,
                  String region, String biografija) {
        this.korisnikId = korisnikId;
        this.fotografija = fotografija;
        this.region = region;
        this.biografija = biografija;
    }

    public String getKorisnikId() {
        return korisnikId;
    }

    public void setKorisnikId(String korisnikId) {
        this.korisnikId = korisnikId;
    }

    public String getFotografija() {
        return fotografija;
    }

    public void setFotografija(String fotografija) {
        this.fotografija = fotografija;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getBiografija() {
        return biografija;
    }

    public void setBiografija(String biografija) {
        this.biografija = biografija;
    }
}
