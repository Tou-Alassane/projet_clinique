package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.ExamenDao;
import brou.djire.tou.projet_clinique.dao.PrestationDao;
import brou.djire.tou.projet_clinique.dao.TraceDao;
import brou.djire.tou.projet_clinique.model.Examen;
import brou.djire.tou.projet_clinique.model.Prestation;
import brou.djire.tou.projet_clinique.util.SessionManager;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ExamenService {

    private final ExamenDao examenDao = new ExamenDao();
    private final PrestationDao prestationDao = new PrestationDao();
    private final TraceDao traceDao = new TraceDao();

    public List<Examen> listerExamens(int idConsultation) throws SQLException {
        return examenDao.findByConsultation(idConsultation);
    }

    public List<Prestation> listerPrestationsExamens() throws SQLException {
        // Retourne uniquement les prestations de type Laboratoire ou Radio
        return prestationDao.findAll().stream()
                .filter(p -> "Laboratoire".equalsIgnoreCase(p.getCategorie()) 
                          || "Radio".equalsIgnoreCase(p.getCategorie()))
                .collect(Collectors.toList());
    }

    public void enregistrerExamen(Examen e) throws SQLException {
        if (e.getResultat() == null || e.getResultat().isBlank()) {
            throw new IllegalArgumentException("Le résultat de l'examen ne peut pas être vide.");
        }
        e.setDateExamen(LocalDateTime.now());
        int id = examenDao.insert(e);
        trace("AJOUT_EXAMEN", "Examen #" + id + " pour la consultation #" + e.getIdConsultation());
    }

    private void trace(String action, String details) throws SQLException {
        if (SessionManager.estConnecte()) {
            traceDao.enregistrer(SessionManager.getUtilisateur().getId(), action, details);
        }
    }
}
