package brou.djire.tou.projet_clinique.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests du calcul du reste à payer d'une facture.
 * Reste à payer = ce que le patient doit (après assurances) - ce qu'il a déjà payé.
 */
@DisplayName("Facture — reste à payer")
class FactureTest {

    @Test
    @DisplayName("Reste = montant patient - montant payé")
    void resteApresPaiementPartiel() {
        Facture f = new Facture();
        f.setMontantPatient(new BigDecimal("6700"));
        f.setMontantPaye(new BigDecimal("2000"));
        assertEquals(new BigDecimal("4700"), f.getResteAPayer());
    }

    @Test
    @DisplayName("Facture soldée : reste = 0")
    void resteZeroSiSolde() {
        Facture f = new Facture();
        f.setMontantPatient(new BigDecimal("6700"));
        f.setMontantPaye(new BigDecimal("6700"));
        assertEquals(0, f.getResteAPayer().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Trop-perçu : reste plafonné à 0 (jamais négatif)")
    void resteJamaisNegatif() {
        Facture f = new Facture();
        f.setMontantPatient(new BigDecimal("5000"));
        f.setMontantPaye(new BigDecimal("8000"));
        assertEquals(0, f.getResteAPayer().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Montants null traités comme zéro")
    void montantsNullTraitesCommeZero() {
        Facture f = new Facture();
        f.setMontantPatient(new BigDecimal("12000"));
        f.setMontantPaye(null);
        assertEquals(new BigDecimal("12000"), f.getResteAPayer());
    }
}
