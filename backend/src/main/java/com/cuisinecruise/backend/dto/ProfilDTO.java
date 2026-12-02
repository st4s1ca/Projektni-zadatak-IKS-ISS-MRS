
package com.cuisinecruise.backend.dto;

public class ProfilDTO {

    private String id;
    private String korisnickoIme;
    private String fotografija;
    private String region;
    private String biografija;
    private long brojObjavljenihRecepata;

    public ProfilDTO() {
    }

    public ProfilDTO(String id, String korisnickoIme,
                     String fotografija, String region,
                     String biografija, long brojObjavljenihRecepata) {
        this.id = id;
        this.korisnickoIme = korisnickoIme;
        this.fotografija = fotografija;
        this.region = region;
        this.biografija = biografija;
        this.brojObjavljenihRecepata = brojObjavljenihRecepata;
    }

    public String getId() {
        return id;
    }

    public String getKorisnickoIme() {
        return korisnickoIme;
    }

    public String getFotografija() {
        return fotografija;
    }

    public String getRegion() {
        return region;
    }

    public String getBiografija() {
        return biografija;
    }

    public long getBrojObjavljenihRecepata() {
        return brojObjavljenihRecepata;
    }
}
