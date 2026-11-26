package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.model.*;
import brou.djire.tou.projet_clinique.service.MedecinService;
import brou.djire.tou.projet_clinique.service.PatientService;
import brou.djire.tou.projet_clinique.service.RendezVousService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class RendezVousController {

    @FXML private TableView<RendezVous> tableRdv;
    @FXML private TableColumn<RendezVous, String> colDate, colPatient, colMedecin, colMotif, colStatut;
    @FXML private ComboBox<Patient> cbPatient;
    @FXML private ComboBox<Medecin> cbMedecin;
    @FXML private DatePicker dpDate;
    @FXML private TextField txtHeure, txtMotif;
    @FXML private CheckBox chkUrgence;

    private final RendezVousService rdvService = new RendezVousService();
    private final PatientService patientService = new PatientService();
    private final MedecinService medecinService = new MedecinService();

    @FXML
    private void initialize() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateRdv() != null ? c.getValue().getDateRdv().format(fmt) : ""));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecin"));
        colMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));
        tableRdv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        cbPatient.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Patient p) { return p == null ? "" : p.getNomComplet(); }
            @Override public Patient fromString(String s) { return null; }
        });
        cbMedecin.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Medecin m) { return m == null ? "" : "Dr " + m.getNomComplet() + " — " + m.getSpecialite(); }
            @Override public Medecin fromString(String s) { return null; }
        });
        dpDate.setValue(LocalDate.now());
        txtHeure.setText("09:00");
        charger();
    }

    private void charger() {
        try {
            tableRdv.setItems(FXCollections.observableArrayList(rdvService.lister()));
            cbPatient.setItems(FXCollections.observableArrayList(patientService.lister()));
            cbMedecin.setItems(FXCollections.observableArrayList(medecinService.lister()));
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML private void planifier() {
        try {
            Patient p = cbPatient.getValue();
            Medecin m = cbMedecin.getValue();
            if (p == null || m == null || dpDate.getValue() == null) {
                alerte(Alert.AlertType.WARNING, "Remplissez patient, médecin et date.");
                return;
            }
            LocalTime heure = LocalTime.parse(txtHeure.getText().trim());
            RendezVous r = new RendezVous();
            r.setIdPatient(p.getId());
            r.setIdMedecin(m.getId());
            if (SessionManager.estAdmin()) r.setIdAdmin(SessionManager.getAdmin().getId());
            r.setDateRdv(LocalDateTime.of(dpDate.getValue(), heure));
            r.setMotif(txtMotif.getText());
            r.setUrgence(chkUrgence.isSelected());
            r.setStatut(StatutRdv.EN_ATTENTE);
            rdvService.planifier(r);
            charger();
            alerte(Alert.AlertType.INFORMATION, "Rendez-vous planifié.");
        } catch (java.time.format.DateTimeParseException ex) {
            alerte(Alert.AlertType.WARNING, "Heure invalide (format attendu HH:mm).");
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML private void confirmer() {
        RendezVous sel = tableRdv.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerte(Alert.AlertType.WARNING, "Sélectionnez un rendez-vous.");
            return;
        }
        if (sel.getStatut() == StatutRdv.ANNULE || sel.getStatut() == StatutRdv.TERMINE) {
            alerte(Alert.AlertType.WARNING, "Ce rendez-vous est " + sel.getStatut().name().toLowerCase()
                    + " : il ne peut plus être confirmé.");
            return;
        }
        try {
            rdvService.changerStatut(sel.getId(), StatutRdv.CONFIRME);
            charger();
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil_admin.fxml", "Administration — MIAGE Health");
    }

    private void alerte(Alert.AlertType type, String msg) {
        new Alert(type, msg, ButtonType.OK).showAndWait();
    }
}
