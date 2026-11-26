package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.PatientDao;
import brou.djire.tou.projet_clinique.model.Patient;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Liste des patients enregistrés (côté secrétaire) — consultation + recherche.
 */
public class ListePatientsController {

    @FXML private Label lblUtilisateur, lblCompte;
    @FXML private TextField txtRecherche;
    @FXML private TableView<Patient> tablePatients;
    @FXML private TableColumn<Patient, String> colDossier, colNom, colNaissance, colSexe, colTel, colGroupe, colAssurance;

    private final PatientDao patientDao = new PatientDao();
    private final ObservableList<Patient> tous = FXCollections.observableArrayList();
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        lblUtilisateur.setText(SessionManager.getNomConnecte() + " — " + SessionManager.getRoleConnecte());
        tablePatients.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colDossier.setCellValueFactory(new PropertyValueFactory<>("numeroDossier"));
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomComplet()));
        colNaissance.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateNaissance() != null ? c.getValue().getDateNaissance().format(fmt) : "—"));
        colSexe.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getSexe() != null ? c.getValue().getSexe() : "—"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colGroupe.setCellValueFactory(new PropertyValueFactory<>("groupeSanguin"));
        colAssurance.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAssurances() != null && !c.getValue().getAssurances().isBlank()
                        ? c.getValue().getAssurances() : "Non assuré"));

        // Double-clic sur une ligne → ouvre la fiche du patient en modification
        tablePatients.setRowFactory(tv -> {
            TableRow<Patient> row = new TableRow<>();
            row.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2 && !row.isEmpty()) {
                    ouvrirFiche(row.getItem());
                }
            });
            return row;
        });

        txtRecherche.textProperty().addListener((o, a, b) -> appliquerFiltre());
        charger();
    }

    private void ouvrirFiche(Patient p) {
        try {
            PatientsController.editer(p);
            NavigationUtil.changerScene(StageHolder.get(), "patients.fxml", "Modifier le patient");
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Impossible d'ouvrir la fiche : " + e.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    @FXML
    private void modifierSelection() {
        Patient sel = tablePatients.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez un patient dans la liste.", ButtonType.OK).showAndWait();
            return;
        }
        ouvrirFiche(sel);
    }

    @FXML
    private void charger() {
        try {
            tous.setAll(patientDao.findAllAvecAssurances());
            appliquerFiltre();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur de chargement : " + e.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    private void appliquerFiltre() {
        String q = txtRecherche.getText() == null ? "" : txtRecherche.getText().trim().toLowerCase(Locale.ROOT);
        List<Patient> filtres = q.isEmpty() ? tous :
                tous.stream().filter(p ->
                        (p.getNomComplet() != null && p.getNomComplet().toLowerCase(Locale.ROOT).contains(q))
                     || (p.getNumeroDossier() != null && p.getNumeroDossier().toLowerCase(Locale.ROOT).contains(q))
                     || (p.getTelephone() != null && p.getTelephone().toLowerCase(Locale.ROOT).contains(q))
                ).toList();
        tablePatients.setItems(FXCollections.observableArrayList(filtres));
        lblCompte.setText(filtres.size() + " patient(s)");
    }

    @FXML
    private void nouveauPatient() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "patients.fxml", "Nouveau patient");
    }

    @FXML
    private void retour() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil_admin.fxml", "Administration — MIAGE Health");
    }

    @FXML
    private void deconnecter() throws Exception {
        SessionManager.deconnecter();
        NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "MIAGE Health — Connexion");
    }
}
