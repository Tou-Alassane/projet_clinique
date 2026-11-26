package brou.djire.tou.projet_clinique.util;

import brou.djire.tou.projet_clinique.model.Administrateur;
import brou.djire.tou.projet_clinique.model.Medecin;

/**
 * Gère la session courante.
 * Soit un Administrateur (secrétaire), soit un Médecin est connecté — jamais les deux.
 */
public final class SessionManager {

    private static Administrateur adminConnecte;
    private static Medecin medecinConnecte;

    private SessionManager() {}

    // ── Admin ──────────────────────────────────────────────
    public static void connecterAdmin(Administrateur a) {
        adminConnecte = a;
        medecinConnecte = null;
    }

    public static Administrateur getAdmin() { return adminConnecte; }

    public static boolean estAdmin() { return adminConnecte != null; }

    // ── Médecin ────────────────────────────────────────────
    public static void connecterMedecin(Medecin m) {
        medecinConnecte = m;
        adminConnecte = null;
    }

    public static Medecin getMedecin() { return medecinConnecte; }

    public static boolean estMedecin() { return medecinConnecte != null; }

    // ── Commun ─────────────────────────────────────────────
    public static boolean estConnecte() {
        return adminConnecte != null || medecinConnecte != null;
    }

    public static String getNomConnecte() {
        if (adminConnecte != null) return adminConnecte.getNomComplet();
        if (medecinConnecte != null) return medecinConnecte.getNomComplet();
        return "";
    }

    public static String getRoleConnecte() {
        if (adminConnecte != null) return "Administrateur";
        if (medecinConnecte != null) return "Médecin — " + medecinConnecte.getSpecialite();
        return "";
    }

    /**
     * Libellé de l'acteur courant, utilisé pour la traçabilité des opérations.
     * Ex : « Admin Kouassi (Administrateur) » ou « Dr Aya Konan (Médecin) ».
     */
    public static String getActeur() {
        if (adminConnecte != null) return adminConnecte.getNomComplet() + " (Administrateur)";
        if (medecinConnecte != null) return "Dr " + medecinConnecte.getNomComplet() + " (Médecin)";
        return "Système";
    }

    public static void deconnecter() {
        adminConnecte = null;
        medecinConnecte = null;
    }
}
