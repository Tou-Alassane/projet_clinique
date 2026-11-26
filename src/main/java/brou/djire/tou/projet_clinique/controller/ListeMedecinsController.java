package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.MedecinDao;
import brou.djire.tou.projet_clinique.model.Medecin;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Locale;

/**
 * Liste des médecins enregistrés (côté secrétaire) — consultation + recherche.
 */
public class ListeMedecinsController {

    @FXML private Label lblUtilisateur, lblCompte;
    @FXML private TextField txtRecherche;
    @FXML private TableView<Medecin> tableMedecins;
    @FXML private TableColumn<Medecin, String> colNom, colSpecialite, colGrade, colContact, colLogin, colDispo;

    private final MedecinDao medecinDao = new MedecinDao();
    private final ObservableList<Medecin> tous = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        lblUtilisateur.setText(SessionManager.getNomConnecte() + " — " + SessionManager.getRoleConnecte());
        tableMedecins.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colNom.setCellValueFactory(c -> new SimpleStringProperty("Dr " + c.getValue().getNomComplet()));
        colSpecialite.setCellValueFactory(new PropertyValueFactory<>("specialite"));
        colGrade.setCellValueFactory(new PropertyValueFactory<>("grade"));
        colContact.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getContact())));
        colLogin.setCellValueFactory(new PropertyValueFactory<>("login"));
        colDispo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isDisponible() ? "Disponible" : "Indisponible"));

        txtRecherche.textProperty().addListener((o, a, b) -> appliquerFiltre());
        charger();
    }

    @FXML
    private void charger() {
        try {
            tous.setAll(medecinDao.findAll());
            appliquerFiltre();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur de chargement : " + e.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    private void appliquerFiltre() {
        String q = txtRecherche.getText() == null ? "" : txtRecherche.getText().trim().toLowerCase(Locale.ROOT);
        List<Medecin> filtres = q.isEmpty() ? tous :
                tous.stream().filter(m ->
                        (m.getNomComplet() != null && m.getNomComplet().toLowerCase(Locale.ROOT).contains(q))
                     || (m.getSpecialite() != null && m.getSpecialite().toLowerCase(Locale.ROOT).contains(q))
                     || (m.getLogin() != null && m.getLogin().toLowerCase(Locale.ROOT).contains(q))
                ).toList();
        tableMedecins.setItems(FXCollections.observableArrayList(filtres));
        lblCompte.setText(filtres.size() + " médecin(s)");
    }

    @FXML
    private void nouveauMedecin() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "inscription.fxml", "Nouveau médecin");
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

    private String nz(String s) { return s == null ? "" : s; }
}
