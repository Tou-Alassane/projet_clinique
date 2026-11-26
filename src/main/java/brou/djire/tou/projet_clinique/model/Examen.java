package brou.djire.tou.projet_clinique.model;

import java.time.LocalDateTime;

public class Examen {
    private int id;
    private int idConsultation;
    private int idPrestation;
    private String resultat;
    private LocalDateTime dateExamen;

    // Champs complémentaires pour l'affichage IHM
    private String libellePrestation;
    private String categoriePrestation;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdConsultation() { return idConsultation; }
    public void setIdConsultation(int idConsultation) { this.idConsultation = idConsultation; }
    public int getIdPrestation() { return idPrestation; }
    public void setIdPrestation(int idPrestation) { this.idPrestation = idPrestation; }
    public String getResultat() { return resultat; }
    public void setResultat(String resultat) { this.resultat = resultat; }
    public LocalDateTime getDateExamen() { return dateExamen; }
    public void setDateExamen(LocalDateTime dateExamen) { this.dateExamen = dateExamen; }
    public String getLibellePrestation() { return libellePrestation; }
    public void setLibellePrestation(String libellePrestation) { this.libellePrestation = libellePrestation; }
    public String getCategoriePrestation() { return categoriePrestation; }
    public void setCategoriePrestation(String categoriePrestation) { this.categoriePrestation = categoriePrestation; }
}
