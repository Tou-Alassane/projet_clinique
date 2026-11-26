package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.PatientDao;
import brou.djire.tou.projet_clinique.dao.TraceDao;
import brou.djire.tou.projet_clinique.model.Patient;
import brou.djire.tou.projet_clinique.util.SessionManager;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PatientService {

    private final PatientDao patientDao = new PatientDao();
    private final TraceDao traceDao = new TraceDao();

    public List<Patient> lister() throws SQLException {
        return patientDao.findAll();
    }

    public Optional<Patient> trouver(int id) throws SQLException {
        return patientDao.findById(id);
    }

    public void enregistrer(Patient p, boolean nouveau) throws SQLException {
        if (nouveau) {
            if (p.getNumeroDossier() == null || p.getNumeroDossier().isBlank()) {
                p.setNumeroDossier(patientDao.genererNumeroDossier());
            }
            patientDao.insert(p);
            trace("CREATION_PATIENT", "Dossier " + p.getNumeroDossier());
        } else {
            patientDao.update(p);
            trace("MODIFICATION_PATIENT", "Patient #" + p.getId());
        }
    }

    private void trace(String action, String details) throws SQLException {
        if (SessionManager.estConnecte()) {
            traceDao.enregistrer(SessionManager.getActeur(), action, details);
        }
    }
}
