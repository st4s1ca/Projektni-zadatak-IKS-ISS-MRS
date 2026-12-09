
package com.cuisinecruise.backend.dto;

public class LoginResponseDTO {

    private String token;
    private String tokenType;
    private String korisnikId;
    private String korisnickoIme;
    private String uloga;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(String token, String korisnikId,
                            String korisnickoIme, String uloga) {
        this.token = token;
        this.tokenType = "Bearer";
        this.korisnikId = korisnikId;
        this.korisnickoIme = korisnickoIme;
        this.uloga = uloga;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getKorisnikId() {
        return korisnikId;
    }

    public String getKorisnickoIme() {
        return korisnickoIme;
    }

    public String getUloga() {
        return uloga;
    }
}
