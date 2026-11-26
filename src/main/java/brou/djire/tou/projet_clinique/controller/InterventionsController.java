package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.model.Intervention;
import brou.djire.tou.projet_clinique.model.Medecin;
import brou.djire.tou.projet_clinique.model.Patient;
import brou.djire.tou.projet_clinique.model.Salle;
import brou.djire.tou.projet_clinique.service.InterventionService;
import brou.djire.tou.projet_clinique.service.MedecinService;
import brou.djire.tou.projet_clinique.service.PatientService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class InterventionsController {

    @FXML private TableView<Intervention> tableInterventions;
    @FXML private TableColumn<Intervention, String> colDate, colPatient, colMedecin, colSalle, colType, colStatut;

    @FXML private ComboBox<Patient> cbPatient;
    @FXML private ComboBox<Medecin> cbMedecin;
    @FXML private ComboBox<Salle> cbSalle;
    @FXML private DatePicker dpDate;
    @FXML private TextField txtHeure;
    @FXML private TextField txtType;
    @FXML private TextArea txtDescription;

    private final InterventionService service = new InterventionService();
    private final PatientService patientService = new PatientService();
    private final MedecinService medecinService = new MedecinService();

    @FXML
    private void initialize() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateIntervention() != null ? c.getValue().getDateIntervention().format(fmt) : ""));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecin"));
        colSalle.setCellValueFactory(new PropertyValueFactory<>("nomSalle"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeIntervention"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        tableInterventions.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupComboBoxes();
        dpDate.setValue(LocalDate.now());
        txtHeure.setText("08:00");

        charger();
    }

    private void setupComboBoxes() {
        cbPatient.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Patient p) { return p == null ? "" : p.getNomComplet(); }
            @Override public Patient fromString(String s) { return null; }
        });
        cbMedecin.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Medecin m) { return m == null ? "" : m.getNomComplet(); }
            @Override public Medecin fromString(String s) { return null; }
        });
        cbSalle.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Salle s) { return s == null ? "" : s.getNom() + " (" + s.getTypeSalle() + ")"; }
            @Override public Salle fromString(String s) { return null; }
        });
    }

    private void charger() {
        try {
            tableInterventions.setItems(FXCollections.observableArrayList(service.lister()));
            cbPatient.setItems(FXCollections.observableArrayList(patientService.lister()));
            cbMedecin.setItems(FXCollections.observableArrayList(medecinService.lister()));
            cbSalle.setItems(FXCollections.observableArrayList(service.listerSalles()));
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur lors du chargement : " + e.getMessage());
        }
    }

    @FXML
    private void planifier() {
        Patient p = cbPatient.getValue();
        Medecin m = cbMedecin.getValue();
        Salle s = cbSalle.getValue();
        String heureStr = txtHeure.getText().trim();
        String type = txtType.getText().trim();
        String desc = txtDescription.getText();

        if (p == null || s == null || dpDate.getValue() == null || type.isEmpty()) {
            alerte(Alert.AlertType.WARNING, "Veuillez remplir le patient, la salle, la date et le type d'intervention.");
            return;
        }

        try {
            LocalTime heure = LocalTime.parse(heureStr);
            LocalDateTime dateHeure = LocalDateTime.of(dpDate.getValue(), heure);

            Intervention i = new Intervention();
            i.setIdPatient(p.getId());
            i.setIdSalle(s.getId());
            if (m != null) {
                i.setIdMedecin(m.getId());
            }
            i.setDateIntervention(dateHeure);
            i.setTypeIntervention(type);
            i.setDescription(desc);

            service.planifier(i);
            charger();
            
            // Nettoyer
            txtType.clear();
            txtDescription.clear();
            
            alerte(Alert.AlertType.INFORMATION, "L'intervention a été planifiée avec succès.");
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void demarrerIntervention() {
        Intervention sel = tableInterventions.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerte(Alert.AlertType.WARNING, "Veuillez sélectionner une intervention dans la liste.");
            return;
        }
        if (!"PLANIFIEE".equals(sel.getStatut())) {
            alerte(Alert.AlertType.WARNING, "Seule une intervention planifiée peut être démarrée.");
            return;
        }
        try {
            service.changerStatut(sel.getId(), "EN_COURS");
            charger();
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    private void terminerIntervention() {
        Intervention sel = tableInterventions.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerte(Alert.AlertType.WARNING, "Veuillez sélectionner une intervention dans la liste.");
            return;
        }
        if (!"EN_COURS".equals(sel.getStatut())) {
            alerte(Alert.AlertType.WARNING, "Seule une intervention en cours peut être terminée.");
            return;
        }
        try {
            service.changerStatut(sel.getId(), "TERMINEE");
            charger();
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil.fxml", "MIAGE Health - Accueil");
    }

    private void alerte(Alert.AlertType type, String msg) {
        new Alert(type, msg, ButtonType.OK).showAndWait();
    }
}
