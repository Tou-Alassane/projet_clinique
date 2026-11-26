package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.dao.AdministrateurDao;
import brou.djire.tou.projet_clinique.dao.MedecinDao;
import brou.djire.tou.projet_clinique.model.Administrateur;
import brou.djire.tou.projet_clinique.model.Medecin;
import brou.djire.tou.projet_clinique.util.PasswordUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Authentifie soit un Administrateur, soit un Médecin.
 */
public class AuthService {

    private final AdministrateurDao adminDao = new AdministrateurDao();
    private final MedecinDao medecinDao      = new MedecinDao();

    public enum TypeConnecte { ADMIN, MEDECIN, INCONNU }

    /**
     * Tente de connecter un admin, puis un médecin.
     * @return le type de compte connecté, ou INCONNU si échec
     */
    public TypeConnecte authentifier(String login, String motDePasse) throws SQLException {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            return TypeConnecte.INCONNU;
        }

        // Cherche d'abord dans administrateur
        Optional<Administrateur> admin = adminDao.findByLogin(login.trim());
        if (admin.isPresent() && PasswordUtil.verify(motDePasse, admin.get().getMotDePasse())) {
            SessionManager.connecterAdmin(admin.get());
            return TypeConnecte.ADMIN;
        }

        // Puis dans medecin
        Optional<Medecin> medecin = medecinDao.findByLogin(login.trim());
        if (medecin.isPresent() && PasswordUtil.verify(motDePasse, medecin.get().getMotDePasse())) {
            SessionManager.connecterMedecin(medecin.get());
            return TypeConnecte.MEDECIN;
        }

        return TypeConnecte.INCONNU;
    }

    public void deconnecter() {
        SessionManager.deconnecter();
    }
}
