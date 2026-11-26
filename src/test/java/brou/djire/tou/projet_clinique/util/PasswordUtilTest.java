package brou.djire.tou.projet_clinique.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour PasswordUtil.
 * Vérifie le hachage SHA-256 et la vérification des mots de passe.
 */
@DisplayName("PasswordUtil — Hachage et vérification des mots de passe")
class PasswordUtilTest {

    @Test
    @DisplayName("hash() ne doit pas retourner null")
    void hashNonNull() {
        assertNotNull(PasswordUtil.hash("monMotDePasse"));
    }

    @Test
    @DisplayName("hash() doit produire une chaîne hexadécimale de 64 caractères (SHA-256)")
    void hashLongueur() {
        String h = PasswordUtil.hash("test");
        assertEquals(64, h.length(), "SHA-256 doit produire 64 caractères hex");
    }

    @Test
    @DisplayName("Deux appels avec le même mot de passe doivent donner le même hash")
    void hashDeterministe() {
        String h1 = PasswordUtil.hash("admin");
        String h2 = PasswordUtil.hash("admin");
        assertEquals(h1, h2);
    }

    @Test
    @DisplayName("Deux mots de passe différents doivent donner des hashs différents")
    void hashDifferentsPourMotsDePasseDifferents() {
        String h1 = PasswordUtil.hash("admin");
        String h2 = PasswordUtil.hash("Admin");
        assertNotEquals(h1, h2, "La casse doit être prise en compte");
    }

    @Test
    @DisplayName("verify() doit retourner true pour le bon mot de passe")
    void verifyCorrect() {
        String hash = PasswordUtil.hash("motDePasse123");
        assertTrue(PasswordUtil.verify("motDePasse123", hash));
    }

    @Test
    @DisplayName("verify() doit retourner false pour un mauvais mot de passe")
    void verifyIncorrect() {
        String hash = PasswordUtil.hash("motDePasse123");
        assertFalse(PasswordUtil.verify("mauvaisMotDePasse", hash));
    }

    @Test
    @DisplayName("verify() doit retourner false pour une chaîne vide")
    void verifyVideFaux() {
        String hash = PasswordUtil.hash("secret");
        assertFalse(PasswordUtil.verify("", hash));
    }

    @Test
    @DisplayName("Le hash du mot de passe admin doit correspondre à la valeur en base")
    void hashAdminCorrespondAuSchema() {
        // Valeur insérée dans schema.sql pour le compte admin (mot de passe : "admin")
        String hashAttendu = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918";
        assertEquals(hashAttendu, PasswordUtil.hash("admin"),
                "Le hash de 'admin' doit correspondre à celui du schema.sql");
    }
}
