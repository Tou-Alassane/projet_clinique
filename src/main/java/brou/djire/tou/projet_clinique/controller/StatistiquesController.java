package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.model.Statistiques;
import brou.djire.tou.projet_clinique.service.StatistiquesService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.text.NumberFormat;
import java.util.Locale;

public class StatistiquesController {

    @FXML private Label lblMedecins, lblRdv, lblConsultations, lblPatients, lblRecettes;

    private final StatistiquesService service = new StatistiquesService();

    @FXML
    private void initialize() {
        actualiser();
    }

    @FXML
    private void actualiser() {
        try {
            Statistiques s = service.chargerTableauDeBord();
            lblMedecins.setText(String.valueOf(s.getMedecinsDisponibles()));
            lblRdv.setText(String.valueOf(s.getRdvEnAttente()));
            lblConsultations.setText(String.valueOf(s.getConsultationsDuJour()));
            lblPatients.setText(String.valueOf(s.getPatientsTotal()));
            NumberFormat nf = NumberFormat.getInstance(Locale.FRANCE);
            lblRecettes.setText(nf.format(s.getRecettesDuJour()));
        } catch (Exception e) {
            lblRecettes.setText("Erreur DB");
        }
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil_admin.fxml", "Administration — MIAGE Health");
    }
}
