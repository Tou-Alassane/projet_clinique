package brou.djire.tou.projet_clinique.model;

import java.math.BigDecimal;

public class Assurance {
    private int id;
    private String nom;
    private BigDecimal tauxPriseEnCharge = BigDecimal.ZERO;
    private String contact;
    private String numeroPolice; // n° de police du patient (rempli via assurance_patient)

    public Assurance() {}

    public String getNumeroPolice() { return numeroPolice; }
    public void setNumeroPolice(String numeroPolice) { this.numeroPolice = numeroPolice; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public BigDecimal getTauxPriseEnCharge() { return tauxPriseEnCharge; }
    public void setTauxPriseEnCharge(BigDecimal tauxPriseEnCharge) { this.tauxPriseEnCharge = tauxPriseEnCharge; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    @Override
    public String toString() { return nom; }
}
