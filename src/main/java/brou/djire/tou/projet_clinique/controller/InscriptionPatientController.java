package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.service.AuthService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class InscriptionPatientController {

    @FXML private TextField txtDossier, txtLogin;
    @FXML private PasswordField txtPassword, txtConfirm;
    @FXML private Label lblErreur, lblSucces;

    private final AuthService authService = new AuthService();

    @FXML
    private void onInscription() {
        masquerMessages();
        try {
            authService.inscrirePatient(txtLogin.getText(), txtPassword.getText(),
                    txtConfirm.getText(), txtDossier.getText());
            lblSucces.setText("Compte créé ! Connectez-vous avec votre identifiant.");
            lblSucces.setVisible(true);
            lblSucces.setManaged(true);
            txtDossier.clear();
            txtLogin.clear();
            txtPassword.clear();
            txtConfirm.clear();
        } catch (IllegalArgumentException e) {
            afficherErreur(e.getMessage());
        } catch (Exception e) {
            afficherErreur("Erreur : " + e.getMessage());
        }
    }

    @FXML private void retourConnexion() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "MIAGE Health - Connexion");
    }

    @FXML private void inscriptionPersonnel() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "inscription.fxml", "Inscription personnel");
    }

    private void masquerMessages() {
        lblErreur.setVisible(false);
        lblErreur.setManaged(false);
        lblSucces.setVisible(false);
        lblSucces.setManaged(false);
    }

    private void afficherErreur(String msg) {
        lblErreur.setText(msg);
        lblErreur.setVisible(true);
        lblErreur.setManaged(true);
    }
}
