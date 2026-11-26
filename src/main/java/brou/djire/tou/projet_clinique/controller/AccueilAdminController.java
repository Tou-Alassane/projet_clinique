package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.FactureDao;
import brou.djire.tou.projet_clinique.dao.MedecinDao;
import brou.djire.tou.projet_clinique.dao.PatientDao;
import brou.djire.tou.projet_clinique.dao.RendezVousDao;
import brou.djire.tou.projet_clinique.dao.ReportRdvDao;
import brou.djire.tou.projet_clinique.model.ReportRdv;
import brou.djire.tou.projet_clinique.service.AuthService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class AccueilAdminController {

    @FXML private Label lblAdmin, lblMedecins, lblPatients, lblRdv, lblRecettes;
    @FXML private Label lblBadgeNotif;
    @FXML private TableView<ReportRdv> tableReports;
    @FXML private TableColumn<ReportRdv, String> colRepDate, colRepMedecin, colRepPatient,
                                                   colRepAncienne, colRepNouvelle, colRepMotif;

    private final PatientDao    patientDao  = new PatientDao();
    private final MedecinDao    medecinDao  = new MedecinDao();
    private final RendezVousDao rdvDao      = new RendezVousDao();
    private final FactureDao    factureDao  = new FactureDao();
    private final ReportRdvDao  reportDao   = new ReportRdvDao();
    private final AuthService   authService = new AuthService();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final NumberFormat nf = NumberFormat.getInstance(Locale.FRANCE);

    @FXML
    private void initialize() {
        if (!SessionManager.estAdmin()) {
            try { NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "Connexion"); }
            catch (Exception ignored) {}
            return;
        }
        lblAdmin.setText(SessionManager.getAdmin().getNomComplet() + " — Administrateur");
        setupTableReports();
        chargerTableauDeBord();
        chargerNotifications();
    }

    private void setupTableReports() {
        tableReports.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colRepDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateReport() != null ? c.getValue().getDateReport().format(fmt) : ""));
        colRepMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecin"));
        colRepPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colRepAncienne.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getAncienneDate() != null ? c.getValue().getAncienneDate().format(fmt) : ""));
        colRepNouvelle.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getNouvelleDate() != null ? c.getValue().getNouvelleDate().format(fmt) : ""));
        colRepMotif.setCellValueFactory(new PropertyValueFactory<>("motifReport"));
    }

    private void chargerTableauDeBord() {
        try {
            lblMedecins.setText(String.valueOf(medecinDao.countDisponibles()));
            lblPatients.setText(String.valueOf(patientDao.count()));
            lblRdv.setText(String.valueOf(rdvDao.countEnAttente()));
            lblRecettes.setText(nf.format(factureDao.recettesDuJour()) + " FCFA");
        } catch (Exception e) {
            lblRecettes.setText("—");
        }
    }

    private void chargerNotifications() {
        try {
            List<ReportRdv> reports = reportDao.findNonLus();
            tableReports.setItems(FXCollections.observableArrayList(reports));
            if (!reports.isEmpty()) {
                lblBadgeNotif.setText(String.valueOf(reports.size()));
                lblBadgeNotif.setVisible(true);
                lblBadgeNotif.setManaged(true);
            } else {
                lblBadgeNotif.setVisible(false);
                lblBadgeNotif.setManaged(false);
            }
        } catch (Exception e) {
            tableReports.setItems(FXCollections.emptyObservableList());
        }
    }

    @FXML
    private void marquerLu() {
        ReportRdv sel = tableReports.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez une notification.", ButtonType.OK).showAndWait();
            return;
        }
        try {
            reportDao.marquerLu(sel.getId());
            chargerNotifications();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    @FXML private void ouvrirPatients()      throws Exception { NavigationUtil.changerScene(StageHolder.get(), "patients.fxml",       "Nouveau patient"); }
    @FXML private void ouvrirListePatients() throws Exception { NavigationUtil.changerScene(StageHolder.get(), "liste_patients.fxml", "Patients enregistrés"); }
    @FXML private void ouvrirRdv()           throws Exception { NavigationUtil.changerScene(StageHolder.get(), "rendezvous.fxml",      "Rendez-vous"); }
    @FXML private void ouvrirConsultations() throws Exception { NavigationUtil.changerScene(StageHolder.get(), "consultations.fxml",   "Consultations"); }
    @FXML private void ouvrirFactures()      throws Exception { NavigationUtil.changerScene(StageHolder.get(), "factures.fxml",        "Facturation"); }
    @FXML private void ouvrirStatistiques()  throws Exception { NavigationUtil.changerScene(StageHolder.get(), "statistiques.fxml",    "Statistiques"); }
    @FXML private void ouvrirInscription()   throws Exception { NavigationUtil.changerScene(StageHolder.get(), "inscription.fxml",     "Nouveau médecin"); }
    @FXML private void ouvrirListeMedecins() throws Exception { NavigationUtil.changerScene(StageHolder.get(), "liste_medecins.fxml",  "Médecins"); }
    @FXML private void ouvrirTraces()        throws Exception { NavigationUtil.changerScene(StageHolder.get(), "traces.fxml",          "Traçabilité"); }

    @FXML
    private void deconnecter() throws Exception {
        authService.deconnecter();
        NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "MIAGE Health — Connexion");
    }
}
