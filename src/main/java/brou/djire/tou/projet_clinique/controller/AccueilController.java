package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.model.Role;
import brou.djire.tou.projet_clinique.model.Statistiques;
import brou.djire.tou.projet_clinique.model.Utilisateur;
import brou.djire.tou.projet_clinique.service.AuthService;
import brou.djire.tou.projet_clinique.service.StatistiquesService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.Locale;

public class AccueilController {

    @FXML private Label lblUtilisateur, lblTitreAccueil, lblSousTitreAccueil, lblSousTitreHeader, lblTitreMenu;
    @FXML private Label lblMedecins, lblRdv, lblConsultations, lblRecettes;
    @FXML private VBox boxStatsClinique, statMedecins, statRdv, statConsultations, statRecettes;
    @FXML private FlowPane menuPersonnel, menuPatient;
    @FXML private Button btnPatients, btnRdv, btnConsultations, btnFactures, btnStats, btnInterventions, btnTraces, btnPersonnel;
    @FXML private Button btnMonDossier, btnMesRdv, btnMesConsultations, btnMesFactures;

    private final StatistiquesService statsService = new StatistiquesService();
    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        Utilisateur u = SessionManager.getUtilisateur();
        if (u == null) {
            return;
        }
        Role role = u.getRole();
        lblUtilisateur.setText(u.getNomComplet() + " — " + libelleRole(role));
        lblTitreAccueil.setText(role.getTitreAccueil());
        lblSousTitreAccueil.setText(role.getSousTitreAccueil());
        lblTitreMenu.setText(role.getLibelleMenu());
        lblSousTitreHeader.setText(role.estPatient()
                ? "Espace patient en ligne"
                : "Cocody — Gestion des consultations médicales");

        if (role.estPatient()) {
            boxStatsClinique.setVisible(false);
            boxStatsClinique.setManaged(false);
            menuPersonnel.setVisible(false);
            menuPersonnel.setManaged(false);
            menuPatient.setVisible(true);
            menuPatient.setManaged(true);
        } else {
            menuPatient.setVisible(false);
            menuPatient.setManaged(false);
            configurerMenuPersonnel(role);
            if (role.afficheTableauDeBordClinique()) {
                chargerStats(role);
            } else {
                boxStatsClinique.setVisible(false);
                boxStatsClinique.setManaged(false);
            }
        }
    }

    private void configurerMenuPersonnel(Role role) {
        appliquer(btnPatients, role.affiche(Role.ModuleMenu.GESTION_PATIENTS));
        appliquer(btnRdv, role.affiche(Role.ModuleMenu.RENDEZ_VOUS));
        appliquer(btnConsultations, role.affiche(Role.ModuleMenu.CONSULTATIONS));
        appliquer(btnFactures, role.affiche(Role.ModuleMenu.FACTURATION));
        appliquer(btnStats, role.affiche(Role.ModuleMenu.STATISTIQUES));
        appliquer(btnInterventions, role.affiche(Role.ModuleMenu.GESTION_INTERVENTIONS));
        appliquer(btnTraces, role.affiche(Role.ModuleMenu.VISU_TRACES));
        appliquer(btnPersonnel, role == Role.ADMIN);
    }

    private void appliquer(Button btn, boolean visible) {
        btn.setVisible(visible);
        btn.setManaged(visible);
    }

    private String libelleRole(Role role) {
        return switch (role) {
            case ADMIN -> "Administrateur";
            case SECRETAIRE -> "Secrétaire";
            case MEDECIN -> "Médecin";
            case INFIRMIER -> "Infirmier(ère)";
            case COMPTABLE -> "Comptable";
            case PATIENT -> "Patient";
        };
    }

    private void chargerStats(Role role) {
        try {
            Statistiques s = statsService.chargerTableauDeBord();
            NumberFormat nf = NumberFormat.getInstance(Locale.FRANCE);
            boolean admin = role == Role.ADMIN;
            boolean secretaire = role == Role.SECRETAIRE;
            boolean comptable = role == Role.COMPTABLE;

            appliquer(statMedecins, admin || secretaire);
            appliquer(statRdv, admin || secretaire);
            appliquer(statConsultations, admin || secretaire);
            appliquer(statRecettes, admin || comptable);

            if (admin || secretaire) {
                lblMedecins.setText(String.valueOf(s.getMedecinsDisponibles()));
                lblRdv.setText(String.valueOf(s.getRdvEnAttente()));
                lblConsultations.setText(String.valueOf(s.getConsultationsDuJour()));
            }
            if (admin || comptable) {
                lblRecettes.setText(nf.format(s.getRecettesDuJour()));
            }
        } catch (Exception e) {
            lblRecettes.setText("—");
        }
    }

    private void appliquer(javafx.scene.layout.Pane pane, boolean visible) {
        pane.setVisible(visible);
        pane.setManaged(visible);
    }

    @FXML private void ouvrirPatients() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "patients.fxml", "Patients");
    }

    @FXML private void ouvrirRdv() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "rendezvous.fxml", "Rendez-vous");
    }

    @FXML private void ouvrirConsultations() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "consultations.fxml", "Consultations");
    }

    @FXML private void ouvrirFactures() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "factures.fxml", "Facturation");
    }

    @FXML private void ouvrirStatistiques() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "statistiques.fxml", "Statistiques");
    }

    @FXML private void ouvrirInterventions() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "interventions.fxml", "Interventions");
    }

    @FXML private void ouvrirTraces() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "traces.fxml", "Journal d'audit");
    }

    @FXML private void ouvrirGestionPersonnel() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "inscription.fxml", "Gestion du personnel");
    }

    @FXML private void ouvrirMonDossier() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "mon_dossier.fxml", "Mon dossier");
    }

    @FXML private void ouvrirMesRdv() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "mes_rdv.fxml", "Mes rendez-vous");
    }

    @FXML private void ouvrirMesConsultations() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "mes_consultations.fxml", "Mes consultations");
    }

    @FXML private void ouvrirMesFactures() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "mes_factures.fxml", "Mes factures");
    }

    @FXML
    private void onDeconnexion() throws Exception {
        authService.deconnecter();
        NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "MIAGE Health - Connexion");
    }
}
