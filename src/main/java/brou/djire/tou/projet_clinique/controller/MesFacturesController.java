package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.FactureDao;
import brou.djire.tou.projet_clinique.model.Facture;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.PatientSession;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MesFacturesController {

    @FXML private TableView<Facture> tableFactures;
    @FXML private TableColumn<Facture, String> colNum, colDate, colTotal, colPaye, colStatut;

    private final FactureDao dao = new FactureDao();
    private final NumberFormat nf = NumberFormat.getInstance(Locale.FRANCE);

    @FXML
    private void initialize() {
        tableFactures.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        colNum.setCellValueFactory(new PropertyValueFactory<>("numeroFacture"));
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateFacture() != null ? c.getValue().getDateFacture().format(fmt) : ""));
        colTotal.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(format(c.getValue().getMontantTotal())));
        colPaye.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(format(c.getValue().getMontantPaye())));
        colStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));
        try {
            tableFactures.setItems(FXCollections.observableArrayList(
                    dao.findByPatient(PatientSession.getIdPatient())));
        } catch (Exception ignored) {
        }
    }

    private String format(BigDecimal v) {
        return v == null ? "0" : nf.format(v);
    }

    @FXML
    private void retourAccueil() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil.fxml", "MIAGE Health - Accueil");
    }
}
