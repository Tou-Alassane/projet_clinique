package brou.djire.tou.projet_clinique.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour l'enum Role.
 * Vérifie les habilitations par rôle (qui voit quoi).
 */
@DisplayName("Role — Habilitations et modules visibles")
class RoleTest {

    // ---- ADMIN ----
    @Test
    @DisplayName("ADMIN voit tous les modules personnel")
    void adminVoitTousLesModulesPersonnel() {
        assertTrue(Role.ADMIN.affiche(Role.ModuleMenu.GESTION_PATIENTS));
        assertTrue(Role.ADMIN.affiche(Role.ModuleMenu.RENDEZ_VOUS));
        assertTrue(Role.ADMIN.affiche(Role.ModuleMenu.CONSULTATIONS));
        assertTrue(Role.ADMIN.affiche(Role.ModuleMenu.FACTURATION));
        assertTrue(Role.ADMIN.affiche(Role.ModuleMenu.STATISTIQUES));
        assertTrue(Role.ADMIN.affiche(Role.ModuleMenu.GESTION_INTERVENTIONS));
        assertTrue(Role.ADMIN.affiche(Role.ModuleMenu.VISU_TRACES));
    }

    @Test
    @DisplayName("ADMIN ne voit pas les modules patient")
    void adminNeVoitPasModulesPatient() {
        assertFalse(Role.ADMIN.affiche(Role.ModuleMenu.MON_DOSSIER));
        assertFalse(Role.ADMIN.affiche(Role.ModuleMenu.MES_RENDEZ_VOUS));
        assertFalse(Role.ADMIN.affiche(Role.ModuleMenu.MES_CONSULTATIONS));
        assertFalse(Role.ADMIN.affiche(Role.ModuleMenu.MES_FACTURES));
    }

    // ---- PATIENT ----
    @Test
    @DisplayName("PATIENT voit uniquement son espace personnel")
    void patientVoitSeulementSonEspace() {
        assertTrue(Role.PATIENT.affiche(Role.ModuleMenu.MON_DOSSIER));
        assertTrue(Role.PATIENT.affiche(Role.ModuleMenu.MES_RENDEZ_VOUS));
        assertTrue(Role.PATIENT.affiche(Role.ModuleMenu.MES_CONSULTATIONS));
        assertTrue(Role.PATIENT.affiche(Role.ModuleMenu.MES_FACTURES));
    }

    @Test
    @DisplayName("PATIENT ne voit pas les modules d'administration")
    void patientNeVoitPasAdministration() {
        assertFalse(Role.PATIENT.affiche(Role.ModuleMenu.GESTION_PATIENTS));
        assertFalse(Role.PATIENT.affiche(Role.ModuleMenu.STATISTIQUES));
        assertFalse(Role.PATIENT.affiche(Role.ModuleMenu.VISU_TRACES));
        assertFalse(Role.PATIENT.affiche(Role.ModuleMenu.FACTURATION));
    }

    // ---- COMPTABLE ----
    @Test
    @DisplayName("COMPTABLE voit uniquement facturation et statistiques")
    void comptableVoitFacturationEtStats() {
        assertTrue(Role.COMPTABLE.affiche(Role.ModuleMenu.FACTURATION));
        assertTrue(Role.COMPTABLE.affiche(Role.ModuleMenu.STATISTIQUES));
        assertFalse(Role.COMPTABLE.affiche(Role.ModuleMenu.GESTION_PATIENTS));
        assertFalse(Role.COMPTABLE.affiche(Role.ModuleMenu.VISU_TRACES));
    }

    // ---- MEDECIN ----
    @Test
    @DisplayName("MEDECIN voit consultations, RDV et patients")
    void medecinVoitSesModules() {
        assertTrue(Role.MEDECIN.affiche(Role.ModuleMenu.CONSULTATIONS));
        assertTrue(Role.MEDECIN.affiche(Role.ModuleMenu.RENDEZ_VOUS));
        assertTrue(Role.MEDECIN.affiche(Role.ModuleMenu.GESTION_PATIENTS));
        assertFalse(Role.MEDECIN.affiche(Role.ModuleMenu.FACTURATION));
        assertFalse(Role.MEDECIN.affiche(Role.ModuleMenu.VISU_TRACES));
    }

    // ---- estPatient / estPersonnel ----
    @Test
    @DisplayName("estPatient() vrai uniquement pour PATIENT")
    void estPatientUniquementPourPatient() {
        assertTrue(Role.PATIENT.estPatient());
        assertFalse(Role.ADMIN.estPatient());
        assertFalse(Role.MEDECIN.estPatient());
        assertFalse(Role.SECRETAIRE.estPatient());
    }

    @Test
    @DisplayName("afficheTableauDeBordClinique() vrai pour ADMIN, SECRETAIRE, COMPTABLE")
    void tableauDeBordPourBonsRoles() {
        assertTrue(Role.ADMIN.afficheTableauDeBordClinique());
        assertTrue(Role.SECRETAIRE.afficheTableauDeBordClinique());
        assertTrue(Role.COMPTABLE.afficheTableauDeBordClinique());
        assertFalse(Role.MEDECIN.afficheTableauDeBordClinique());
        assertFalse(Role.PATIENT.afficheTableauDeBordClinique());
        assertFalse(Role.INFIRMIER.afficheTableauDeBordClinique());
    }
}
