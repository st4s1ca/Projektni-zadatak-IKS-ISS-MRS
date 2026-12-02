
package com.cuisinecruise.backend.dto;

public class IzmenaProfilaDTO {

    private String region;
    private String biografija;

    public IzmenaProfilaDTO() {
    }

    public IzmenaProfilaDTO(String region, String biografija) {
        this.region = region;
        this.biografija = biografija;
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
