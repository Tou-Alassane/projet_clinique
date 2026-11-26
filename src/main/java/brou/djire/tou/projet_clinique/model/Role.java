package brou.djire.tou.projet_clinique.model;

/**
 * Habilitations et modules visibles selon le rôle connecté.
 */
public enum Role {
    ADMIN,
    SECRETAIRE,
    MEDECIN,
    INFIRMIER,
    COMPTABLE,
    PATIENT;

    public enum ModuleMenu {
        GESTION_PATIENTS,
        RENDEZ_VOUS,
        CONSULTATIONS,
        FACTURATION,
        STATISTIQUES,
        MON_DOSSIER,
        MES_RENDEZ_VOUS,
        MES_CONSULTATIONS,
        MES_FACTURES,
        GESTION_INTERVENTIONS,
        VISU_TRACES
    }

    public boolean affiche(ModuleMenu module) {
        return switch (this) {
            case ADMIN -> module != ModuleMenu.MON_DOSSIER && module != ModuleMenu.MES_RENDEZ_VOUS
                    && module != ModuleMenu.MES_CONSULTATIONS && module != ModuleMenu.MES_FACTURES;
            case SECRETAIRE -> module == ModuleMenu.GESTION_PATIENTS || module == ModuleMenu.RENDEZ_VOUS
                    || module == ModuleMenu.CONSULTATIONS || module == ModuleMenu.FACTURATION
                    || module == ModuleMenu.GESTION_INTERVENTIONS;
            case MEDECIN -> module == ModuleMenu.RENDEZ_VOUS || module == ModuleMenu.CONSULTATIONS
                    || module == ModuleMenu.GESTION_PATIENTS || module == ModuleMenu.GESTION_INTERVENTIONS;
            case INFIRMIER -> module == ModuleMenu.CONSULTATIONS || module == ModuleMenu.GESTION_PATIENTS
                    || module == ModuleMenu.GESTION_INTERVENTIONS;
            case COMPTABLE -> module == ModuleMenu.FACTURATION || module == ModuleMenu.STATISTIQUES;
            case PATIENT -> module == ModuleMenu.MON_DOSSIER || module == ModuleMenu.MES_RENDEZ_VOUS
                    || module == ModuleMenu.MES_CONSULTATIONS || module == ModuleMenu.MES_FACTURES;
        };
    }

    public boolean estPersonnel() {
        return this != PATIENT;
    }

    public boolean estPatient() {
        return this == PATIENT;
    }

    public boolean afficheTableauDeBordClinique() {
        return this == ADMIN || this == SECRETAIRE || this == COMPTABLE;
    }

    public String getTitreAccueil() {
        return switch (this) {
            case ADMIN -> "Administration — Tableau de bord";
            case SECRETAIRE -> "Accueil secrétariat";
            case MEDECIN -> "Espace praticien";
            case INFIRMIER -> "Espace soins infirmiers";
            case COMPTABLE -> "Espace comptabilité";
            case PATIENT -> "Espace patient";
        };
    }

    public String getSousTitreAccueil() {
        return switch (this) {
            case ADMIN -> "Pilotage global de la clinique MIAGE Health";
            case SECRETAIRE -> "Patients, rendez-vous et facturation à l'accueil";
            case MEDECIN -> "Consultations et suivi médical des patients";
            case INFIRMIER -> "Suivi des patients et des consultations en cours";
            case COMPTABLE -> "Factures, paiements et indicateurs financiers";
            case PATIENT -> "Consultez votre dossier, vos rendez-vous et vos factures";
        };
    }

    public String getLibelleMenu() {
        return switch (this) {
            case ADMIN -> "Modules d'administration";
            case SECRETAIRE -> "Modules secrétariat";
            case MEDECIN -> "Modules médecin";
            case INFIRMIER -> "Modules infirmier";
            case COMPTABLE -> "Modules comptabilité";
            case PATIENT -> "Mon espace santé";
        };
    }
}
