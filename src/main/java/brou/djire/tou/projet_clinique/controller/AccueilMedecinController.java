package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.RendezVousDao;
import brou.djire.tou.projet_clinique.dao.ReportRdvDao;
import brou.djire.tou.projet_clinique.model.Medecin;
import brou.djire.tou.projet_clinique.model.RendezVous;
import brou.djire.tou.projet_clinique.model.ReportRdv;
import brou.djire.tou.projet_clinique.model.StatutRdv;
import brou.djire.tou.projet_clinique.service.AuthService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AccueilMedecinController {

    @FXML private Label lblMedecin, lblSpecialite;
    @FXML private TabPane tabPane;

    // Onglet RDV du jour
    @FXML private TableView<RendezVous> tableRdvJour;
    @FXML private TableColumn<RendezVous, String> colJourDate, colJourPatient, colJourMotif, colJourStatut, colJourTel;

    // Onglet RDV à venir
    @FXML private TableView<RendezVous> tableRdvAvenir;
    @FXML private TableColumn<RendezVous, String> colAvenirDate, colAvenirPatient, colAvenirMotif, colAvenirStatut;

    // Formulaire de report
    @FXML private DatePicker dpNouvelleDate;
    @FXML private TextField txtNouvelleHeure;
    @FXML private TextField txtMotifReport;
    @FXML private Label lblInfoReport;

    private final RendezVousDao rdvDao    = new RendezVousDao();
    private final ReportRdvDao  reportDao = new ReportRdvDao();
    private final AuthService   authService = new AuthService();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    private void initialize() {
        Medecin m = SessionManager.getMedecin();
        if (m == null) {
            try { NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "Connexion"); }
            catch (Exception ignored) {}
            return;
        }
        lblMedecin.setText("Dr " + m.getNomComplet());
        lblSpecialite.setText(m.getSpecialite() + " — " + m.getGrade());

        setupTableJour();
        setupTableAvenir();
        charger();
    }

    private void setupTableJour() {
        tableRdvJour.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colJourDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateRdv() != null ? c.getValue().getDateRdv().format(fmt) : ""));
        colJourPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colJourMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colJourStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));
        colJourTel.setCellValueFactory(new PropertyValueFactory<>("telephonePatient"));
    }

    private void setupTableAvenir() {
        tableRdvAvenir.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colAvenirDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateRdv() != null ? c.getValue().getDateRdv().format(fmt) : ""));
        colAvenirPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colAvenirMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colAvenirStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));
    }

    private void charger() {
        Medecin m = SessionManager.getMedecin();
        try {
            tableRdvJour.setItems(FXCollections.observableArrayList(
                    rdvDao.findDuJourByMedecin(m.getId())));
            tableRdvAvenir.setItems(FXCollections.observableArrayList(
                    rdvDao.findAVenirByMedecin(m.getId())));
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur chargement : " + e.getMessage());
        }
    }

    @FXML
    private void reporterRdv() {
        RendezVous sel = tableRdvJour.getSelectionModel().getSelectedItem();
        if (sel == null) sel = tableRdvAvenir.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerte(Alert.AlertType.WARNING, "Sélectionnez un rendez-vous à reporter.");
            return;
        }
        if (dpNouvelleDate.getValue() == null || txtNouvelleHeure.getText().isBlank()) {
            alerte(Alert.AlertType.WARNING, "Indiquez la nouvelle date et l'heure.");
            return;
        }
        try {
            java.time.LocalTime heure = java.time.LocalTime.parse(txtNouvelleHeure.getText().trim());
            LocalDateTime nouvelleDate = LocalDateTime.of(dpNouvelleDate.getValue(), heure);

            if (!nouvelleDate.isAfter(LocalDateTime.now())) {
                alerte(Alert.AlertType.WARNING, "La nouvelle date doit être dans le futur.");
                return;
            }

            ReportRdv report = new ReportRdv();
            report.setIdRdv(sel.getId());
            report.setIdMedecin(SessionManager.getMedecin().getId());
            report.setAncienneDate(sel.getDateRdv());
            report.setNouvelleDate(nouvelleDate);
            report.setMotifReport(txtMotifReport.getText().trim());
            reportDao.insert(report);

            // Met à jour le RDV
            rdvDao.updateDate(sel.getId(), nouvelleDate, StatutRdv.REPORTE);

            lblInfoReport.setText("✓ RDV reporté au " + nouvelleDate.format(fmt) +
                    " — L'administrateur a été notifié.");
            lblInfoReport.setVisible(true);
            lblInfoReport.setManaged(true);

            // Nettoyer
            dpNouvelleDate.setValue(null);
            txtNouvelleHeure.clear();
            txtMotifReport.clear();
            charger();
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur report : " + e.getMessage());
        }
    }

    @FXML
    private void ouvrirConsultations() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "consultations_medecin.fxml", "Mes consultations");
    }

    @FXML
    private void deconnecter() throws Exception {
        authService.deconnecter();
        NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "MIAGE Health — Connexion");
    }

    private void alerte(Alert.AlertType type, String msg) {
        new Alert(type, msg, ButtonType.OK).showAndWait();
    }
}
