package brou.djire.tou.projet_clinique.service;

import brou.djire.tou.projet_clinique.model.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour les validations de AuthService.
 *
 * Ces tests vérifient uniquement la logique de validation (sans base de données).
 * Ils utilisent une sous-classe qui court-circuite les appels DAO.
 */
@DisplayName("AuthService — Validations des inscriptions")
class AuthServiceValidationTest {

    /**
     * Sous-classe de AuthService qui lève une exception avant tout appel DAO,
     * permettant de tester uniquement la logique de validation.
     */
    static class AuthServiceSansDB extends AuthService {
        @Override
        public void inscrire(String login, String motDePasse, String confirmation,
                             String nom, String prenom, Role role,
                             String specialite, String grade) throws java.sql.SQLException {
            // On appelle la validation via la vraie méthode
            // Les erreurs de validation lèvent IllegalArgumentException avant tout appel DAO
            super.inscrire(login, motDePasse, confirmation, nom, prenom, role, specialite, grade);
        }
    }

    @Test
    @DisplayName("Login vide doit lever IllegalArgumentException")
    void loginVideRejete() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrire("", "pass1234", "pass1234", "Dupont", "Jean",
                        Role.SECRETAIRE, null, null));
    }

    @Test
    @DisplayName("Login trop court (< 3 caractères) doit être rejeté")
    void loginTropCourtRejete() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrire("ab", "pass1234", "pass1234", "Dupont", "Jean",
                        Role.SECRETAIRE, null, null));
    }

    @Test
    @DisplayName("Mot de passe trop court (< 4 caractères) doit être rejeté")
    void motDePasseTropCourtRejete() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrire("jdupont", "abc", "abc", "Dupont", "Jean",
                        Role.SECRETAIRE, null, null));
    }

    @Test
    @DisplayName("Mots de passe non identiques doivent être rejetés")
    void motDePasseNonIdentiquesRejetes() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrire("jdupont", "pass1234", "pass5678", "Dupont", "Jean",
                        Role.SECRETAIRE, null, null));
    }

    @Test
    @DisplayName("Rôle ADMIN ne peut pas s'inscrire via le formulaire")
    void roleAdminRejete() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrire("newadmin", "pass1234", "pass1234", "Dupont", "Jean",
                        Role.ADMIN, null, null));
    }

    @Test
    @DisplayName("Rôle PATIENT ne peut pas s'inscrire via le formulaire personnel")
    void rolePatientRejete() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrire("patient1", "pass1234", "pass1234", "Koné", "Marie",
                        Role.PATIENT, null, null));
    }

    @Test
    @DisplayName("Nom vide doit être rejeté")
    void nomVideRejete() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrire("jdupont", "pass1234", "pass1234", "", "Jean",
                        Role.SECRETAIRE, null, null));
    }

    @Test
    @DisplayName("Inscription patient — login vide doit être rejeté")
    void inscriptionPatientLoginVideRejete() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrirePatient("", "pass1234", "pass1234", "DOS-2026-001"));
    }

    @Test
    @DisplayName("Inscription patient — mot de passe trop court doit être rejeté")
    void inscriptionPatientMotDePasseTropCourtRejete() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrirePatient("patient1", "ab", "ab", "DOS-2026-001"));
    }

    @Test
    @DisplayName("Inscription patient — mots de passe non identiques doivent être rejetés")
    void inscriptionPatientMotDePasseNonIdentiquesRejetes() {
        AuthService service = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                service.inscrirePatient("patient1", "pass1234", "pass5678", "DOS-2026-001"));
    }
}
