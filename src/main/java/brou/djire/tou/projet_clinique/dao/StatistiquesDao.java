package brou.djire.tou.projet_clinique.dao;

import brou.djire.tou.projet_clinique.model.Statistiques;

import java.sql.SQLException;

public class StatistiquesDao {

    private final MedecinDao medecinDao = new MedecinDao();
    private final RendezVousDao rdvDao = new RendezVousDao();
    private final ConsultationDao consultationDao = new ConsultationDao();
    private final PatientDao patientDao = new PatientDao();
    private final FactureDao factureDao = new FactureDao();

    public Statistiques charger() throws SQLException {
        Statistiques s = new Statistiques();
        s.setMedecinsDisponibles(medecinDao.countDisponibles());
        s.setRdvEnAttente(rdvDao.countEnAttente());
        s.setConsultationsDuJour(consultationDao.countDuJour());
        s.setPatientsTotal(patientDao.count());
        s.setRecettesDuJour(factureDao.recettesDuJour());
        return s;
    }
}
