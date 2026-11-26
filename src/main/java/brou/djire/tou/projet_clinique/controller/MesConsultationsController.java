package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.model.Consultation;
import brou.djire.tou.projet_clinique.service.ConsultationService;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.PatientSession;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;

public class MesConsultationsController {

    @FXML private TableView<Consultation> tableConsult;
    @FXML private TableColumn<Consultation, String> colDate, colMedecin, colType, colDiagnostic, colStatut;

    private final ConsultationService service = new ConsultationService();

    @FXML
    private void initialize() {
        tableConsult.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateConsultation() != null ? c.getValue().getDateConsultation().format(fmt) : ""));
        colMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecin"));
        colType.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getTypeConsultation() != null ? c.getValue().getTypeConsultation().name() : ""));
        colDiagnostic.setCellValueFactory(new PropertyValueFactory<>("diagnostic"));
        colStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));
        try {
            tableConsult.setItems(FXCollections.observableArrayList(
                    service.historiquePatient(PatientSession.getIdPatient())));
        } catch (Exception e) {
            new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR,
                    "Impossible de charger les consultations : " + e.getMessage(),
                    javafx.scene.control.ButtonType.OK).showAndWait();
        }
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil.fxml", "MIAGE Health - Accueil");
    }
}
