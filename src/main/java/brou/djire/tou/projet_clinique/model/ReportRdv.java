package brou.djire.tou.projet_clinique.model;

import java.time.LocalDateTime;

public class ReportRdv {
    private int id;
    private int idRdv;
    private int idMedecin;
    private LocalDateTime ancienneDate;
    private LocalDateTime nouvelleDate;
    private String motifReport;
    private boolean notifAdminLue;
    private LocalDateTime dateReport;
    // Champs joints
    private String nomMedecin;
    private String nomPatient;

    public ReportRdv() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdRdv() { return idRdv; }
    public void setIdRdv(int idRdv) { this.idRdv = idRdv; }
    public int getIdMedecin() { return idMedecin; }
    public void setIdMedecin(int idMedecin) { this.idMedecin = idMedecin; }
    public LocalDateTime getAncienneDate() { return ancienneDate; }
    public void setAncienneDate(LocalDateTime ancienneDate) { this.ancienneDate = ancienneDate; }
    public LocalDateTime getNouvelleDate() { return nouvelleDate; }
    public void setNouvelleDate(LocalDateTime nouvelleDate) { this.nouvelleDate = nouvelleDate; }
    public String getMotifReport() { return motifReport; }
    public void setMotifReport(String motifReport) { this.motifReport = motifReport; }
    public boolean isNotifAdminLue() { return notifAdminLue; }
    public void setNotifAdminLue(boolean notifAdminLue) { this.notifAdminLue = notifAdminLue; }
    public LocalDateTime getDateReport() { return dateReport; }
    public void setDateReport(LocalDateTime dateReport) { this.dateReport = dateReport; }
    public String getNomMedecin() { return nomMedecin; }
    public void setNomMedecin(String nomMedecin) { this.nomMedecin = nomMedecin; }
    public String getNomPatient() { return nomPatient; }
    public void setNomPatient(String nomPatient) { this.nomPatient = nomPatient; }
}
