package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.ConsultationDao;
import brou.djire.tou.projet_clinique.dao.TraceDao;
import brou.djire.tou.projet_clinique.model.Consultation;
import brou.djire.tou.projet_clinique.model.StatutConsultation;
import brou.djire.tou.projet_clinique.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class ConsultationService {

    private final ConsultationDao dao = new ConsultationDao();
    private final TraceDao traceDao = new TraceDao();

    public List<Consultation> lister() throws SQLException {
        return dao.findAll();
    }

    /**
     * Ouvre une consultation (statut EN_COURS) pour un patient auprès d'un médecin.
     * Le médecin la complétera ensuite depuis son interface.
     */
    public int creer(Consultation c) throws SQLException {
        if (c.getStatut() == null) {
            c.setStatut(StatutConsultation.EN_COURS);
        }
        int id = dao.insert(c);
        trace("OUVERTURE_CONSULTATION", "Consultation #" + id + " (patient #" + c.getIdPatient() + ")");
        return id;
    }

    private void trace(String action, String details) throws SQLException {
        if (SessionManager.estConnecte()) {
            traceDao.enregistrer(SessionManager.getActeur(), action, details);
        }
    }
}
