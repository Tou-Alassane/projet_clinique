package brou.djire.tou.projet_clinique.model;

import java.math.BigDecimal;

public class Traitement {
    private int id;
    private int idConsultation;
    private String libelle;
    private String type; // MEDICAMENT, ACTE_MEDICAL, EXAMEN, AUTRE
    private String dosage;
    private String duree;
    private int quantite = 1;
    private BigDecimal prixUnitaire = BigDecimal.ZERO;
    private String notes;

    public Traitement() {}

    public BigDecimal getMontant() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdConsultation() { return idConsultation; }
    public void setIdConsultation(int idConsultation) { this.idConsultation = idConsultation; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    public String getDuree() { return duree; }
    public void setDuree(String duree) { this.duree = duree; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
