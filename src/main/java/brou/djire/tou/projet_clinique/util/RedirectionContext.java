package brou.djire.tou.projet_clinique.util;

import brou.djire.tou.projet_clinique.model.Patient;
import brou.djire.tou.projet_clinique.model.Medecin;

public class RedirectionContext {
    private static Patient patientAControler;
    private static Medecin medecinAControler;
    private static boolean redirectionActive = false;

    public static Patient getPatientAControler() {
        return patientAControler;
    }

    public static void setPatientAControler(Patient patient) {
        patientAControler = patient;
    }

    public static Medecin getMedecinAControler() {
        return medecinAControler;
    }

    public static void setMedecinAControler(Medecin medecin) {
        medecinAControler = medecin;
    }

    public static boolean isRedirectionActive() {
        return redirectionActive;
    }

    public static void setRedirectionActive(boolean active) {
        redirectionActive = active;
    }

    public static void reset() {
        patientAControler = null;
        medecinAControler = null;
        redirectionActive = false;
    }
}
