package brou.djire.tou.projet_clinique.util;

/** Utilitaire ponctuel : exécuter pour afficher les hash SHA-256 des comptes démo. */
public final class HashGenerator {

    public static void main(String[] args) {
        for (String login : new String[]{"admin", "secretaire", "medecin", "comptable"}) {
            System.out.println(login + " -> " + PasswordUtil.hash(login));
        }
    }

    private HashGenerator() {}
}
