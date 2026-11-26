package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.InterventionDao;
import brou.djire.tou.projet_clinique.dao.SalleDao;
import brou.djire.tou.projet_clinique.dao.TraceDao;
import brou.djire.tou.projet_clinique.model.Intervention;
import brou.djire.tou.projet_clinique.model.Salle;
import brou.djire.tou.projet_clinique.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class InterventionService {

    private final InterventionDao interventionDao = new InterventionDao();
    private final SalleDao salleDao = new SalleDao();
    private final TraceDao traceDao = new TraceDao();

    public List<Intervention> lister() throws SQLException {
        return interventionDao.findAll();
    }

    public List<Intervention> filtrer(String type, String statut) throws SQLException {
        return interventionDao.findByCriteria(type, statut);
    }

    public List<Salle> listerSalles() throws SQLException {
        return salleDao.findAll();
    }

    public void planifier(Intervention i) throws SQLException {
        if (i.getTypeIntervention() == null || i.getTypeIntervention().isBlank()) {
            throw new IllegalArgumentException("Le type d'intervention est obligatoire.");
        }
        if (i.getDateIntervention() == null) {
            throw new IllegalArgumentException("La date de l'intervention est obligatoire.");
        }
        i.setStatut("PLANIFIEE");
        int id = interventionDao.insert(i);
        trace("PLANIFICATION_INTERVENTION", "Intervention #" + id + " (" + i.getTypeIntervention() + ")");
    }

    public void changerStatut(int id, String statut) throws SQLException {
        interventionDao.updateStatut(id, statut);
        trace("CHANGEMENT_STATUT_INTERVENTION", "Intervention #" + id + " passé à " + statut);
    }

    private void trace(String action, String details) throws SQLException {
        if (SessionManager.estConnecte()) {
            traceDao.enregistrer(SessionManager.getUtilisateur().getId(), action, details);
        }
    }
}
