
package com.cuisinecruise.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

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
