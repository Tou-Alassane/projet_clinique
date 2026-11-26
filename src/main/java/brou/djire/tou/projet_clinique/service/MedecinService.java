package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.AdministrateurDao;
import brou.djire.tou.projet_clinique.dao.MedecinDao;
import brou.djire.tou.projet_clinique.dao.TraceDao;
import brou.djire.tou.projet_clinique.model.Medecin;
import brou.djire.tou.projet_clinique.util.PasswordUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

public class MedecinService {

    private final MedecinDao dao = new MedecinDao();
    private final AdministrateurDao adminDao = new AdministrateurDao();
    private final TraceDao traceDao = new TraceDao();

    public List<Medecin> lister() throws SQLException {
        return dao.findAll();
    }

    /**
     * Enregistre un nouveau médecin (réservé à l'administrateur).
     * Valide les champs, vérifie l'unicité du login et hache le mot de passe.
     *
     * @return l'identifiant du médecin créé
     */
    public int inscrireMedecin(Medecin m, String motDePasse, String confirmation) throws SQLException {
        exiger(m.getNom(), "Le nom est obligatoire.");
        exiger(m.getPrenom(), "Le prénom est obligatoire.");
        exiger(m.getLogin(), "L'identifiant est obligatoire.");
        exiger(m.getSpecialite(), "La spécialité est obligatoire.");
        exiger(m.getGrade(), "Le grade est obligatoire.");

        if (m.getLogin().trim().length() < 3) {
            throw new IllegalArgumentException("L'identifiant doit contenir au moins 3 caractères.");
        }
        if (motDePasse == null || motDePasse.length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 4 caractères.");
        }
        if (!motDePasse.equals(confirmation)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }

        String login = m.getLogin().trim();
        if (dao.existsByLogin(login) || adminDao.existsByLogin(login)) {
            throw new IllegalArgumentException("Cet identifiant est déjà utilisé.");
        }

        m.setLogin(login);
        m.setMotDePasse(PasswordUtil.hash(motDePasse));
        int id = dao.insert(m);

        if (SessionManager.estConnecte()) {
            traceDao.enregistrer(SessionManager.getActeur(), "CREATION_MEDECIN",
                    "Médecin #" + id + " — Dr " + m.getNomComplet() + " (" + m.getSpecialite() + ")");
        }
        return id;
    }

    private void exiger(String valeur, String message) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
