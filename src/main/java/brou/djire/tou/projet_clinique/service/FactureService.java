package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.FactureDao;
import brou.djire.tou.projet_clinique.dao.PrestationDao;
import brou.djire.tou.projet_clinique.dao.TraceDao;
import brou.djire.tou.projet_clinique.model.Facture;
import brou.djire.tou.projet_clinique.model.Prestation;
import brou.djire.tou.projet_clinique.model.StatutFacture;
import brou.djire.tou.projet_clinique.util.SessionManager;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class FactureService {

    private final FactureDao factureDao = new FactureDao();
    private final PrestationDao prestationDao = new PrestationDao();
    private final TraceDao traceDao = new TraceDao();

    public List<Facture> lister() throws SQLException {
        return factureDao.findAll();
    }

    public List<Prestation> listerPrestations() throws SQLException {
        return prestationDao.findAll();
    }

    public int genererFacture(int idConsultation, int idPrestation) throws SQLException {
        List<Prestation> prestations = prestationDao.findAll();
        Prestation prestation = prestations.stream()
                .filter(p -> p.getId() == idPrestation)
                .findFirst()
                .orElseThrow(() -> new SQLException("Prestation introuvable"));

        Facture f = new Facture();
        f.setIdConsultation(idConsultation);
        f.setNumeroFacture(factureDao.genererNumero());
        f.setMontantTotal(prestation.getPrix());
        f.setMontantAssurance(BigDecimal.ZERO);
        f.setMontantPaye(BigDecimal.ZERO);
        f.setStatut(StatutFacture.EMISE);

        int idFacture = factureDao.insert(f);
        factureDao.insertLigne(idFacture, prestation.getLibelle(), 1, prestation.getPrix());
        trace("EMISSION_FACTURE", f.getNumeroFacture());
        return idFacture;
    }

    public void enregistrerPaiement(int idFacture, BigDecimal montantPaye, BigDecimal montantAssurance)
            throws SQLException {
        StatutFacture statut = StatutFacture.PARTIELLE;
        if (montantPaye.compareTo(BigDecimal.ZERO) > 0) {
            statut = StatutFacture.PAYEE;
        }
        factureDao.updatePaiement(idFacture, montantPaye, montantAssurance, statut);
        trace("PAIEMENT_FACTURE", "Facture #" + idFacture);
    }

    private void trace(String action, String details) throws SQLException {
        if (SessionManager.estConnecte()) {
            traceDao.enregistrer(SessionManager.getUtilisateur().getId(), action, details);
        }
    }
}
