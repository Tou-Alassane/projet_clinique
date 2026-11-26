package brou.djire.tou.projet_clinique.util;

import brou.djire.tou.projet_clinique.model.Administrateur;
import brou.djire.tou.projet_clinique.model.Medecin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SessionManager — session admin / médecin")
class SessionManagerTest {

    @BeforeEach
    @AfterEach
    void reinitialiser() {
        SessionManager.deconnecter();
    }

    @Test
    @DisplayName("Au démarrage, personne n'est connecté")
    void pasConnecteParDefaut() {
        assertFalse(SessionManager.estConnecte());
        assertFalse(SessionManager.estAdmin());
        assertFalse(SessionManager.estMedecin());
    }

    @Test
    @DisplayName("connecterAdmin() marque l'administrateur connecté")
    void connexionAdmin() {
        Administrateur a = new Administrateur();
        a.setNom("Kouassi"); a.setPrenom("Admin");
        SessionManager.connecterAdmin(a);

        assertTrue(SessionManager.estConnecte());
        assertTrue(SessionManager.estAdmin());
        assertFalse(SessionManager.estMedecin());
        assertTrue(SessionManager.getActeur().contains("Administrateur"));
    }

    @Test
    @DisplayName("connecterMedecin() remplace la session admin")
    void connexionMedecinRemplaceAdmin() {
        Administrateur a = new Administrateur();
        a.setNom("Kouassi"); a.setPrenom("Admin");
        SessionManager.connecterAdmin(a);

        Medecin m = new Medecin();
        m.setNom("Konan"); m.setPrenom("Aya"); m.setSpecialite("Médecine générale");
        SessionManager.connecterMedecin(m);

        assertTrue(SessionManager.estMedecin());
        assertFalse(SessionManager.estAdmin());
        assertNull(SessionManager.getAdmin());
        assertEquals(m, SessionManager.getMedecin());
        assertTrue(SessionManager.getActeur().startsWith("Dr "));
    }

    @Test
    @DisplayName("deconnecter() vide la session")
    void deconnexion() {
        Medecin m = new Medecin();
        m.setNom("Diallo"); m.setPrenom("Moussa");
        SessionManager.connecterMedecin(m);
        SessionManager.deconnecter();

        assertFalse(SessionManager.estConnecte());
        assertEquals("Système", SessionManager.getActeur());
    }
}
