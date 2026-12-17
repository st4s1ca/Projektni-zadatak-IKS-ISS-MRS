package com.cuisinecruise.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "fotografija_komentara")
public class FotografijaKomentara {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "komentar_id", nullable = false)
    private Long komentarId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    protected FotografijaKomentara() {}

    public FotografijaKomentara(Long komentarId, String url) {
        this.komentarId = komentarId;
        this.url = url;
    }

    public Long getId() { return id; }
    public Long getKomentarId() { return komentarId; }
    public String getUrl() { return url; }
}
