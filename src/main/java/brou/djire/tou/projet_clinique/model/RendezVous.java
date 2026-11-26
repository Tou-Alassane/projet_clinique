package brou.djire.tou.projet_clinique.model;

import java.time.LocalDateTime;

public class RendezVous {
    private int id;
    private int idPatient;
    private int idMedecin;
    private Integer idAdmin;
    private LocalDateTime dateRdv;
    private String motif;
    private boolean urgence;
    private StatutRdv statut;
    private String notes;
    private LocalDateTime dateCreation;
    // Champs joints
    private String nomPatient;
    private String nomMedecin;
    private String telephonePatient;

    public RendezVous() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPatient() { return idPatient; }
    public void setIdPatient(int idPatient) { this.idPatient = idPatient; }
    public int getIdMedecin() { return idMedecin; }
    public void setIdMedecin(int idMedecin) { this.idMedecin = idMedecin; }
    public Integer getIdAdmin() { return idAdmin; }
    public void setIdAdmin(Integer idAdmin) { this.idAdmin = idAdmin; }
    public LocalDateTime getDateRdv() { return dateRdv; }
    public void setDateRdv(LocalDateTime dateRdv) { this.dateRdv = dateRdv; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public boolean isUrgence() { return urgence; }
    public void setUrgence(boolean urgence) { this.urgence = urgence; }
    public StatutRdv getStatut() { return statut; }
    public void setStatut(StatutRdv statut) { this.statut = statut; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public String getNomPatient() { return nomPatient; }
    public void setNomPatient(String nomPatient) { this.nomPatient = nomPatient; }
    public String getNomMedecin() { return nomMedecin; }
    public void setNomMedecin(String nomMedecin) { this.nomMedecin = nomMedecin; }
    public String getTelephonePatient() { return telephonePatient; }
    public void setTelephonePatient(String telephonePatient) { this.telephonePatient = telephonePatient; }
}
