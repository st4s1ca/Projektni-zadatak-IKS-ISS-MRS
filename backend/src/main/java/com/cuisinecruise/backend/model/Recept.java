
package com.cuisinecruise.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import org.hibernate.annotations.ListIndexBase;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Recept {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String naziv;

	@Column(name = "opis", columnDefinition = "TEXT")
	private String opis;

	private Integer brojPorcija;
	private Integer trajanjePripremeMinuti;
	private String regionAutora;
	private String autorId;
	private String imageUrl;

	@JsonIgnore
	@ElementCollection
	@CollectionTable(name = "fotografija_recepta", joinColumns = @JoinColumn(name = "recept_id"))
	@OrderColumn(name = "redni_broj")
	@ListIndexBase(1)
	@Column(name = "url", nullable = false, columnDefinition = "TEXT")
	private List<String> fotografije = new ArrayList<>();

	@Column(columnDefinition = "TEXT")
	private String videoUrl;
	@Column(columnDefinition = "TEXT")
	private String videoLink;
	private String drzava;
	private String regionPorekla;
	private String grad;
	private Double sirina;
	private Double duzina;
	@Column(columnDefinition = "TEXT")
	private String prica;

	@Column(name = "moderisan", nullable = false)
	private boolean moderisan;

	@Column(name = "tip_jela_id")
	private Long tipJelaId;

	@Column(name = "tip_obroka_id")
	private Long tipObrokaId;

	@Column(name = "tip_ishrane_id")
	private Long tipIshraneId;

	public Recept() {
	}

	public Recept(
			Long id,
			String naziv,
			Integer brojPorcija,
			Integer trajanjePripremeMinuti,
			String regionAutora,
			String autorId) {

		this.id = id;
		this.naziv = naziv;
		this.brojPorcija = brojPorcija;
		this.trajanjePripremeMinuti = trajanjePripremeMinuti;
		this.regionAutora = regionAutora;
		this.autorId = autorId;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNaziv() {
		return naziv;
	}

	public void setNaziv(String naziv) {
		this.naziv = naziv;
	}

	public String getOpis() {
		return opis;
	}

	public void setOpis(String opis) {
		this.opis = opis;
	}

	public Integer getBrojPorcija() {
		return brojPorcija;
	}

	public void setBrojPorcija(Integer brojPorcija) {
		this.brojPorcija = brojPorcija;
	}

	public Integer getTrajanjePripremeMinuti() {
		return trajanjePripremeMinuti;
	}

	public void setTrajanjePripremeMinuti(
			Integer trajanjePripremeMinuti) {
		this.trajanjePripremeMinuti = trajanjePripremeMinuti;
	}

	public String getRegionAutora() {
		return regionAutora;
	}

	public void setRegionAutora(String regionAutora) {
		this.regionAutora = regionAutora;
	}

	public String getAutorId() {
		return autorId;
	}

	public void setAutorId(String autorId) {
		this.autorId = autorId;
	}

	public boolean isModerisan() { return moderisan; }

	public void setModerisan(boolean moderisan) { this.moderisan = moderisan; }

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public List<String> getFotografije() { return fotografije; }
	public String getVideoUrl() { return videoUrl; }
	public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
	public String getVideoLink() { return videoLink; }
	public void setVideoLink(String videoLink) { this.videoLink = videoLink; }
	public String getDrzava() { return drzava; }
	public void setDrzava(String drzava) { this.drzava = drzava; }
	public String getRegionPorekla() { return regionPorekla; }
	public void setRegionPorekla(String regionPorekla) { this.regionPorekla = regionPorekla; }
	public String getGrad() { return grad; }
	public void setGrad(String grad) { this.grad = grad; }
	public Double getSirina() { return sirina; }
	public void setSirina(Double sirina) { this.sirina = sirina; }
	public Double getDuzina() { return duzina; }
	public void setDuzina(Double duzina) { this.duzina = duzina; }
	public String getPrica() { return prica; }
	public void setPrica(String prica) { this.prica = prica; }

	public Long getTipJelaId() {
		return tipJelaId;
	}

	public void setTipJelaId(Long tipJelaId) {
		this.tipJelaId = tipJelaId;
	}

	public Long getTipObrokaId() {
		return tipObrokaId;
	}

	public void setTipObrokaId(Long tipObrokaId) {
		this.tipObrokaId = tipObrokaId;
	}

	public Long getTipIshraneId() {
		return tipIshraneId;
	}

	public void setTipIshraneId(Long tipIshraneId) {
		this.tipIshraneId = tipIshraneId;
	}
}
