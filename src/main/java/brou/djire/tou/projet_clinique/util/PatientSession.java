package brou.djire.tou.projet_clinique.util;

import brou.djire.tou.projet_clinique.model.Utilisateur;

public final class PatientSession {

    private PatientSession() {}

    public static int getIdPatient() {
        Utilisateur u = SessionManager.getUtilisateur();
        if (u == null || u.getIdPatient() == null) {
            throw new IllegalStateException("Aucun dossier patient lié à ce compte.");
        }
        return u.getIdPatient();
    }
}
