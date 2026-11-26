package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.model.Patient;
import brou.djire.tou.projet_clinique.service.PatientService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.PatientSession;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.format.DateTimeFormatter;

public class MonDossierController {

    @FXML private Label lblDossier, lblNom, lblNaissance, lblTel, lblAdresse, lblAssurance;

    private final PatientService patientService = new PatientService();

    @FXML
    private void initialize() {
        try {
            Patient p = patientService.trouver(PatientSession.getIdPatient()).orElseThrow();
            lblDossier.setText(p.getNumeroDossier());
            lblNom.setText(p.getNomComplet());
            lblNaissance.setText(p.getDateNaissance() != null
                    ? p.getDateNaissance().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "—");
            lblTel.setText(p.getTelephone() != null ? p.getTelephone() : "—");
            lblAdresse.setText(p.getAdresse() != null ? p.getAdresse() : "—");
            lblAssurance.setText(p.getAssurance() != null ? p.getAssurance() : "Aucune");
        } catch (Exception e) {
            lblNom.setText("Impossible de charger le dossier.");
        }
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil.fxml", "MIAGE Health - Accueil");
    }
}
