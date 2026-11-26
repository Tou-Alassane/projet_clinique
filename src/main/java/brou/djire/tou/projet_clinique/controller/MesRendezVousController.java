package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.RendezVousDao;
import brou.djire.tou.projet_clinique.model.RendezVous;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.PatientSession;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;

public class MesRendezVousController {

    @FXML private TableView<RendezVous> tableRdv;
    @FXML private TableColumn<RendezVous, String> colDate, colMedecin, colMotif, colStatut;

    private final RendezVousDao dao = new RendezVousDao();

    @FXML
    private void initialize() {
        tableRdv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateHeure() != null ? c.getValue().getDateHeure().format(fmt) : ""));
        colMedecin.setCellValueFactory(new PropertyValueFactory<>("nomMedecin"));
        colMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));
        try {
            tableRdv.setItems(FXCollections.observableArrayList(
                    dao.findByPatient(PatientSession.getIdPatient())));
        } catch (Exception ignored) {
        }
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil.fxml", "MIAGE Health - Accueil");
    }
}
