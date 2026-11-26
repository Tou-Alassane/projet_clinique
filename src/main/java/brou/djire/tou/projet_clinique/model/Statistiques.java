package brou.djire.tou.projet_clinique.model;

import java.math.BigDecimal;

public class Statistiques {
    private long medecinsDisponibles;
    private long rdvEnAttente;
    private long consultationsDuJour;
    private long patientsTotal;
    private BigDecimal recettesDuJour;

    public long getMedecinsDisponibles() { return medecinsDisponibles; }
    public void setMedecinsDisponibles(long medecinsDisponibles) { this.medecinsDisponibles = medecinsDisponibles; }
    public long getRdvEnAttente() { return rdvEnAttente; }
    public void setRdvEnAttente(long rdvEnAttente) { this.rdvEnAttente = rdvEnAttente; }
    public long getConsultationsDuJour() { return consultationsDuJour; }
    public void setConsultationsDuJour(long consultationsDuJour) { this.consultationsDuJour = consultationsDuJour; }
    public long getPatientsTotal() { return patientsTotal; }
    public void setPatientsTotal(long patientsTotal) { this.patientsTotal = patientsTotal; }
    public BigDecimal getRecettesDuJour() { return recettesDuJour; }
    public void setRecettesDuJour(BigDecimal recettesDuJour) { this.recettesDuJour = recettesDuJour; }
}
