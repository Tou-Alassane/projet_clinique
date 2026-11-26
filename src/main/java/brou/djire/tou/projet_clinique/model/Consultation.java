package brou.djire.tou.projet_clinique.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Consultation {
    private int id;
    private int idPatient;
    private int idMedecin;
    private Integer idRdv;
    private int idService;
    private LocalDateTime dateConsultation;
    // Constantes vitales
    private String taille;
    private String poids;
    private String temperature;
    private String tension;
    private String pouls;
    // Actes médicaux
    private String motifConsultation;
    private String diagnostic;
    private String prescription;
    private String acteMedical;
    private String acteConsultation;
    private String autres;
    private LocalDate dateControle;
    private StatutConsultation statut = StatutConsultation.EN_COURS;
    // Champs joints
    private String nomPatient;
    private String nomMedecin;
    private String libelleService;

    public Consultation() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPatient() { return idPatient; }
    public void setIdPatient(int idPatient) { this.idPatient = idPatient; }
    public int getIdMedecin() { return idMedecin; }
    public void setIdMedecin(int idMedecin) { this.idMedecin = idMedecin; }
    public Integer getIdRdv() { return idRdv; }
    public void setIdRdv(Integer idRdv) { this.idRdv = idRdv; }
    public int getIdService() { return idService; }
    public void setIdService(int idService) { this.idService = idService; }
    public LocalDateTime getDateConsultation() { return dateConsultation; }
    public void setDateConsultation(LocalDateTime dateConsultation) { this.dateConsultation = dateConsultation; }
    public String getTaille() { return taille; }
    public void setTaille(String taille) { this.taille = taille; }
    public String getPoids() { return poids; }
    public void setPoids(String poids) { this.poids = poids; }
    public String getTemperature() { return temperature; }
    public void setTemperature(String temperature) { this.temperature = temperature; }
    public String getTension() { return tension; }
    public void setTension(String tension) { this.tension = tension; }
    public String getPouls() { return pouls; }
    public void setPouls(String pouls) { this.pouls = pouls; }
    public String getMotifConsultation() { return motifConsultation; }
    public void setMotifConsultation(String motifConsultation) { this.motifConsultation = motifConsultation; }
    public String getDiagnostic() { return diagnostic; }
    public void setDiagnostic(String diagnostic) { this.diagnostic = diagnostic; }
    public String getPrescription() { return prescription; }
    public void setPrescription(String prescription) { this.prescription = prescription; }
    public String getActeMedical() { return acteMedical; }
    public void setActeMedical(String acteMedical) { this.acteMedical = acteMedical; }
    public String getActeConsultation() { return acteConsultation; }
    public void setActeConsultation(String acteConsultation) { this.acteConsultation = acteConsultation; }
    public String getAutres() { return autres; }
    public void setAutres(String autres) { this.autres = autres; }
    public LocalDate getDateControle() { return dateControle; }
    public void setDateControle(LocalDate dateControle) { this.dateControle = dateControle; }
    public StatutConsultation getStatut() { return statut; }
    public void setStatut(StatutConsultation statut) { this.statut = statut; }
    public String getNomPatient() { return nomPatient; }
    public void setNomPatient(String nomPatient) { this.nomPatient = nomPatient; }
    public String getNomMedecin() { return nomMedecin; }
    public void setNomMedecin(String nomMedecin) { this.nomMedecin = nomMedecin; }
    public String getLibelleService() { return libelleService; }
    public void setLibelleService(String libelleService) { this.libelleService = libelleService; }
}
