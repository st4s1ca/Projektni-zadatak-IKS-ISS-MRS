
package com.cuisinecruise.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "korisnik")
public class Korisnik {

    @Id
    private String id;

    @Column(name = "korisnicko_ime")
    private String korisnickoIme;

    private String email;

    private String lozinka;

    private boolean admin;

    @Column(name = "aktiviran_nalog")
    private boolean aktivanNalog;

    public Korisnik() {
    }

    public Korisnik(String id, String korisnickoIme,
                    String email, String lozinka,
                    boolean admin, boolean aktivanNalog) {
        this.id = id;
        this.korisnickoIme = korisnickoIme;
        this.email = email;
        this.lozinka = lozinka;
        this.admin = admin;
        this.aktivanNalog = aktivanNalog;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getKorisnickoIme() {
        return korisnickoIme;
    }

    public void setKorisnickoIme(String korisnickoIme) {
        this.korisnickoIme = korisnickoIme;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLozinka() {
        return lozinka;
    }

    public void setLozinka(String lozinka) {
        this.lozinka = lozinka;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public boolean isAktivanNalog() {
        return aktivanNalog;
    }

    public void setAktivanNalog(boolean aktivanNalog) {
        this.aktivanNalog = aktivanNalog;
    }
}
