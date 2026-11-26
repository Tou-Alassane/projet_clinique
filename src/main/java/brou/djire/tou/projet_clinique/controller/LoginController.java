package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.service.AuthService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField txtLogin;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblErreur;

    private final AuthService authService = new AuthService();

    @FXML
    private void onConnexion() {
        lblErreur.setVisible(false);
        lblErreur.setManaged(false);

        String login = txtLogin.getText();
        String mdp   = txtPassword.getText();

        if (login == null || login.isBlank() || mdp == null || mdp.isBlank()) {
            afficherErreur("Veuillez saisir l'identifiant et le mot de passe.");
            return;
        }

        try {
            AuthService.TypeConnecte type = authService.authentifier(login, mdp);
            switch (type) {
                case ADMIN   -> NavigationUtil.changerScene(
                        StageHolder.get(), "accueil_admin.fxml", "Administration — MIAGE Health");
                case MEDECIN -> NavigationUtil.changerScene(
                        StageHolder.get(), "accueil_medecin.fxml", "Espace médecin — MIAGE Health");
                default      -> afficherErreur("Identifiant ou mot de passe incorrect.");
            }
        } catch (Exception e) {
            afficherErreur("Erreur de connexion : " + e.getMessage());
        }
    }

    private void afficherErreur(String msg) {
        lblErreur.setText(msg);
        lblErreur.setVisible(true);
        lblErreur.setManaged(true);
    }
}
