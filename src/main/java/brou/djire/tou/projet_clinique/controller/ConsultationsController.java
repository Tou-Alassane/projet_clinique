package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.ServiceDao;
import brou.djire.tou.projet_clinique.model.*;
import brou.djire.tou.projet_clinique.service.ConsultationService;
import brou.djire.tou.projet_clinique.service.MedecinService;
import brou.djire.tou.projet_clinique.service.PatientService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Écran d'administration : la secrétaire attribue un médecin à un patient
 * en ouvrant une consultation. Le médecin la complète ensuite depuis son espace.
 */
public class ConsultationsController {

    @FXML private TableView<Consultation> tableConsult;
    @FXML private TableColumn<Consultation, String> colDate, colPatient, colMedecin, colService, colStatut;
    @FXML private ComboBox<Patient> cbPatient;
    @FXML private ComboBox<Medecin> cbMedecin;
    @FXML private ComboBox<Service> cbService;
    @FXML private TextField txtMotif;

    private final ConsultationService service = new ConsultationService();
    private final PatientService patientService = new PatientService();
    private final MedecinService medecinService = new MedecinService();
    private final ServiceDao serviceDao = new ServiceDao();

    @FXML
    private void initialize() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateConsultation() != null ? c.getValue().getDateConsultation().format(fmt) : ""));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecin"));
        colService.setCellValueFactory(new PropertyValueFactory<>("libelleService"));
        colStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));
        tableConsult.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        cbPatient.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Patient p) { return p == null ? "" : p.getNomComplet() + " — " + p.getNumeroDossier(); }
            @Override public Patient fromString(String s) { return null; }
        });
        cbMedecin.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Medecin m) { return m == null ? "" : "Dr " + m.getNomComplet() + " — " + m.getSpecialite(); }
            @Override public Medecin fromString(String s) { return null; }
        });
        charger();
    }

    private void charger() {
        try {
            tableConsult.setItems(FXCollections.observableArrayList(service.lister()));
            cbPatient.setItems(FXCollections.observableArrayList(patientService.lister()));
            cbMedecin.setItems(FXCollections.observableArrayList(medecinService.lister()));
            cbService.setItems(FXCollections.observableArrayList(serviceDao.findAll()));
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    private void creer() {
        Patient p = cbPatient.getValue();
        Medecin m = cbMedecin.getValue();
        Service s = cbService.getValue();
        if (p == null || m == null || s == null) {
            alerte(Alert.AlertType.WARNING, "Sélectionnez le patient, le médecin et le service.");
            return;
        }
        try {
            Consultation c = new Consultation();
            c.setIdPatient(p.getId());
            c.setIdMedecin(m.getId());
            c.setIdService(s.getId());
            c.setDateConsultation(LocalDateTime.now());
            c.setMotifConsultation(txtMotif.getText() != null ? txtMotif.getText().trim() : null);
            c.setStatut(StatutConsultation.EN_COURS);
            service.creer(c);
            txtMotif.clear();
            charger();
            alerte(Alert.AlertType.INFORMATION,
                    "Consultation ouverte pour " + p.getNomComplet()
                    + ". Dr " + m.getNomComplet() + " la retrouvera dans son espace.");
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil_admin.fxml", "Administration — MIAGE Health");
    }

    private void alerte(Alert.AlertType type, String msg) {
        new Alert(type, msg, ButtonType.OK).showAndWait();
    }
}
