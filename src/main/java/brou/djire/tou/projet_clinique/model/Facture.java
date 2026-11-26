package brou.djire.tou.projet_clinique.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Facture {
    private int id;
    private int idConsultation;
    private String numeroFacture;
    private LocalDateTime dateFacture;
    private BigDecimal montantSoins       = BigDecimal.ZERO;
    private BigDecimal montantConsultation = BigDecimal.ZERO;
    private BigDecimal montantTotal        = BigDecimal.ZERO;
    private BigDecimal tauxAssurance1      = BigDecimal.ZERO;
    private BigDecimal montantAssurance1   = BigDecimal.ZERO;
    private BigDecimal tauxAssurance2      = BigDecimal.ZERO;
    private BigDecimal montantAssurance2   = BigDecimal.ZERO;
    private BigDecimal montantPatient      = BigDecimal.ZERO;
    private BigDecimal montantPaye         = BigDecimal.ZERO;
    private StatutFacture statut;
    private String notesCaisse;
    // Champs joints
    private String nomPatient;

    public Facture() {}

    public BigDecimal getResteAPayer() {
        BigDecimal paye = montantPaye != null ? montantPaye : BigDecimal.ZERO;
        BigDecimal patient = montantPatient != null ? montantPatient : BigDecimal.ZERO;
        BigDecimal reste = patient.subtract(paye);
        return reste.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : reste;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdConsultation() { return idConsultation; }
    public void setIdConsultation(int idConsultation) { this.idConsultation = idConsultation; }
    public String getNumeroFacture() { return numeroFacture; }
    public void setNumeroFacture(String numeroFacture) { this.numeroFacture = numeroFacture; }
    public LocalDateTime getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDateTime dateFacture) { this.dateFacture = dateFacture; }
    public BigDecimal getMontantSoins() { return montantSoins; }
    public void setMontantSoins(BigDecimal montantSoins) { this.montantSoins = montantSoins; }
    public BigDecimal getMontantConsultation() { return montantConsultation; }
    public void setMontantConsultation(BigDecimal montantConsultation) { this.montantConsultation = montantConsultation; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public BigDecimal getTauxAssurance1() { return tauxAssurance1; }
    public void setTauxAssurance1(BigDecimal tauxAssurance1) { this.tauxAssurance1 = tauxAssurance1; }
    public BigDecimal getMontantAssurance1() { return montantAssurance1; }
    public void setMontantAssurance1(BigDecimal montantAssurance1) { this.montantAssurance1 = montantAssurance1; }
    public BigDecimal getTauxAssurance2() { return tauxAssurance2; }
    public void setTauxAssurance2(BigDecimal tauxAssurance2) { this.tauxAssurance2 = tauxAssurance2; }
    public BigDecimal getMontantAssurance2() { return montantAssurance2; }
    public void setMontantAssurance2(BigDecimal montantAssurance2) { this.montantAssurance2 = montantAssurance2; }
    public BigDecimal getMontantPatient() { return montantPatient; }
    public void setMontantPatient(BigDecimal montantPatient) { this.montantPatient = montantPatient; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public StatutFacture getStatut() { return statut; }
    public void setStatut(StatutFacture statut) { this.statut = statut; }
    public String getNotesCaisse() { return notesCaisse; }
    public void setNotesCaisse(String notesCaisse) { this.notesCaisse = notesCaisse; }
    public String getNomPatient() { return nomPatient; }
    public void setNomPatient(String nomPatient) { this.nomPatient = nomPatient; }
}
