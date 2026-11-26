package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.model.Medecin;
import brou.djire.tou.projet_clinique.service.MedecinService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Formulaire d'inscription d'un médecin — réservé à l'administrateur.
 * Correspond à la table `medecin` (nom, prénom, contact, grade, spécialité, CNI, login, mot de passe).
 */
public class InscriptionController {

    @FXML private TextField txtLogin, txtNom, txtPrenom, txtContact, txtCni, txtEmail, txtSpecialite, txtGrade;
    @FXML private PasswordField txtPassword, txtConfirm;
    @FXML private Label lblErreur, lblSucces;

    private final MedecinService medecinService = new MedecinService();

    @FXML
    private void initialize() {
        // Défense en profondeur : accès réservé à l'administrateur connecté
        if (!SessionManager.estAdmin()) {
            try { NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "MIAGE Health — Connexion"); }
            catch (Exception ignored) {}
        }
    }

    @FXML
    private void onInscription() {
        masquerMessages();
        try {
            Medecin m = new Medecin();
            m.setNom(txtNom.getText().trim());
            m.setPrenom(txtPrenom.getText().trim());
            m.setLogin(txtLogin.getText().trim());
            m.setContact(txtContact.getText().trim());
            m.setCni(txtCni.getText().trim());
            m.setEmail(txtEmail.getText().trim());
            m.setSpecialite(txtSpecialite.getText().trim());
            m.setGrade(txtGrade.getText().trim());

            medecinService.inscrireMedecin(m, txtPassword.getText(), txtConfirm.getText());

            lblSucces.setText("✓ Médecin créé : Dr " + m.getNomComplet()
                    + " — identifiant « " + m.getLogin() + " ». Il peut maintenant se connecter.");
            lblSucces.setVisible(true);
            lblSucces.setManaged(true);
            viderFormulaire();
        } catch (IllegalArgumentException e) {
            afficherErreur(e.getMessage());
        } catch (Exception e) {
            afficherErreur("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil_admin.fxml", "Administration — MIAGE Health");
    }

    private void viderFormulaire() {
        txtLogin.clear(); txtNom.clear(); txtPrenom.clear();
        txtContact.clear(); txtCni.clear(); txtEmail.clear();
        txtSpecialite.clear(); txtGrade.clear();
        txtPassword.clear(); txtConfirm.clear();
    }

    private void masquerMessages() {
        lblErreur.setVisible(false); lblErreur.setManaged(false);
        lblSucces.setVisible(false); lblSucces.setManaged(false);
    }

    private void afficherErreur(String msg) {
        lblErreur.setText(msg);
        lblErreur.setVisible(true);
        lblErreur.setManaged(true);
    }
}
