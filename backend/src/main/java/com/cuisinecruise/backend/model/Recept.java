package com.cuisinecruise.backend.model;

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
	private Integer brojPorcija;
	private Integer trajanjePripremeMinuti;
	private String regionAutora;
	private String autorId;
	private String imageUrl;
	
	public Recept() {
		
	}
	public Recept(Long id, String naziv, Integer brojPorcija, Integer trajanjePripremeMinuti, String regionAutora,
			String autorId) {
		super();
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
	public Integer getBrojPorcija() {
		return brojPorcija;
	}
	public void setBrojPorcija(Integer brojPorcija) {
		this.brojPorcija = brojPorcija;
	}
	public Integer getTrajanjePripremeMinuti() {
		return trajanjePripremeMinuti;
	}
	public void setTrajanjePripremeMinuti(Integer trajanjePripremeMinuti) {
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
	public String getImageUrl() {
		return imageUrl;
	}
	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}
}
