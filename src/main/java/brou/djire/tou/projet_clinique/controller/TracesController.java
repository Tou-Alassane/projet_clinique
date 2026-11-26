package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.TraceDao;
import brou.djire.tou.projet_clinique.model.OperationTrace;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;

public class TracesController {

    @FXML private TableView<OperationTrace> tableTraces;
    @FXML private TableColumn<OperationTrace, String> colDate, colActeur, colAction, colDetails;

    private final TraceDao traceDao = new TraceDao();

    @FXML
    private void initialize() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        
        tableTraces.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateOperation() != null ? c.getValue().getDateOperation().format(fmt) : ""));
        colActeur.setCellValueFactory(new PropertyValueFactory<>("acteur"));
        colAction.setCellValueFactory(new PropertyValueFactory<>("action"));
        colDetails.setCellValueFactory(new PropertyValueFactory<>("details"));

        actualiser();
    }

    @FXML
    private void actualiser() {
        try {
            tableTraces.setItems(FXCollections.observableArrayList(traceDao.findAll()));
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur de chargement : " + e.getMessage(), ButtonType.OK).show();
        }
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil_admin.fxml", "Administration — MIAGE Health");
    }
}
