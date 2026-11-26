package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.RendezVousDao;
import brou.djire.tou.projet_clinique.dao.TraceDao;
import brou.djire.tou.projet_clinique.model.RendezVous;
import brou.djire.tou.projet_clinique.model.StatutRdv;
import brou.djire.tou.projet_clinique.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class RendezVousService {

    private final RendezVousDao dao = new RendezVousDao();
    private final TraceDao traceDao = new TraceDao();

    public List<RendezVous> lister() throws SQLException {
        return dao.findAll();
    }

    public void planifier(RendezVous r) throws SQLException {
        if (r.getStatut() == null) {
            r.setStatut(StatutRdv.EN_ATTENTE);
        }
        dao.insert(r);
        trace("PLANIFICATION_RDV", "RDV patient #" + r.getIdPatient());
    }

    public void changerStatut(int id, StatutRdv statut) throws SQLException {
        dao.updateStatut(id, statut);
        trace("MODIFICATION_RDV", "RDV #" + id + " -> " + statut);
    }

    private void trace(String action, String details) throws SQLException {
        if (SessionManager.estConnecte()) {
            traceDao.enregistrer(SessionManager.getActeur(), action, details);
        }
    }
}
