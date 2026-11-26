package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.ConsultationDao;
import brou.djire.tou.projet_clinique.dao.PatientDao;
import brou.djire.tou.projet_clinique.dao.TraitementDao;
import brou.djire.tou.projet_clinique.model.*;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Espace médecin : la liste de gauche présente les patients à consulter.
 * Le médecin sélectionne un patient, clique sur « Consulter », puis remplit
 * le dossier (constantes, diagnostic, traitements) et clôture la consultation.
 */
public class ConsultationsMedecinController {

    // Liste des consultations du médecin
    @FXML private TableView<Consultation> tableConsult;
    @FXML private TableColumn<Consultation, String> colDate, colPatient, colStatut;

    // Zone de détail (masquée tant que « Consulter » n'a pas été cliqué)
    @FXML private Label lblAucun, lblEnTete;
    @FXML private ScrollPane paneDetail;

    // Dossier patient
    @FXML private Label lblDossierNom, lblDossierDossier, lblDossierNaissance, lblDossierSexe,
                        lblDossierGroupe, lblDossierAntecedents, lblDossierTel, lblDossierMotif;

    // Constantes vitales
    @FXML private TextField txtTaille, txtPoids, txtTemp, txtTension, txtPouls;

    // Actes médicaux
    @FXML private TextArea txtDiagnostic, txtPrescription;
    @FXML private TextField txtActeMedical;
    @FXML private DatePicker dpControle;

    // Traitements
    @FXML private TableView<Traitement> tableTraitements;
    @FXML private TableColumn<Traitement, String> colTrtLibelle, colTrtType, colTrtDosage;
    @FXML private TableColumn<Traitement, Integer> colTrtQte;
    @FXML private TableColumn<Traitement, BigDecimal> colTrtPrix;
    @FXML private TextField txtTrtLibelle, txtTrtDosage, txtTrtDuree, txtTrtQte, txtTrtPrix;
    @FXML private ComboBox<String> cbTrtType;
    @FXML private Label lblTotalTraitements;

    private final ConsultationDao consultationDao = new ConsultationDao();
    private final TraitementDao   traitementDao   = new TraitementDao();
    private final PatientDao      patientDao      = new PatientDao();
    private Consultation consultationCourante;
    private final DateTimeFormatter fmt     = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final DateTimeFormatter fmtDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        Medecin m = SessionManager.getMedecin();
        if (m == null) {
            try { NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "Connexion"); }
            catch (Exception ignored) {}
            return;
        }
        setupTableConsult();
        setupTableTraitements();
        cbTrtType.setItems(FXCollections.observableArrayList("MEDICAMENT", "ACTE_MEDICAL", "EXAMEN", "AUTRE"));
        cbTrtType.setValue("MEDICAMENT");
        masquerDetail();
        chargerConsultations();
    }

    private void setupTableConsult() {
        tableConsult.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateConsultation() != null ? c.getValue().getDateConsultation().format(fmt) : ""));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(statutLisible(c.getValue().getStatut())));
    }

    private void setupTableTraitements() {
        tableTraitements.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colTrtLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        colTrtType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colTrtDosage.setCellValueFactory(new PropertyValueFactory<>("dosage"));
        colTrtQte.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colTrtPrix.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
    }

    private void chargerConsultations() {
        try {
            List<Consultation> list = consultationDao.findByMedecin(SessionManager.getMedecin().getId());
            tableConsult.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur : " + e.getMessage());
        }
    }

    /** Ouvre le dossier du patient sélectionné pour la consultation. */
    @FXML
    private void consulter() {
        Consultation sel = tableConsult.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerte(Alert.AlertType.WARNING, "Sélectionnez un patient dans la liste, puis cliquez sur « Consulter ».");
            return;
        }
        if (sel.getStatut() == StatutConsultation.TERMINEE) {
            alerte(Alert.AlertType.INFORMATION, "Cette consultation est déjà terminée : vous la consultez en lecture.");
        }
        consultationCourante = sel;
        chargerDossierPatient(sel);
        preRemplirActes(sel);
        chargerTraitements(sel.getId());
        lblEnTete.setText("Consultation de " + sel.getNomPatient());
        afficherDetail();
    }

    private void chargerDossierPatient(Consultation c) {
        try {
            Optional<Patient> opt = patientDao.findById(c.getIdPatient());
            opt.ifPresent(p -> {
                lblDossierNom.setText(p.getNomComplet());
                lblDossierDossier.setText(p.getNumeroDossier());
                lblDossierNaissance.setText(p.getDateNaissance() != null ? p.getDateNaissance().format(fmtDate) : "—");
                lblDossierSexe.setText(p.getSexe() != null ? p.getSexe() : "—");
                lblDossierGroupe.setText(p.getGroupeSanguin() != null && !p.getGroupeSanguin().isBlank() ? p.getGroupeSanguin() : "—");
                lblDossierTel.setText(p.getTelephone() != null && !p.getTelephone().isBlank() ? p.getTelephone() : "—");
                lblDossierAntecedents.setText(p.getAntecedents() != null && !p.getAntecedents().isBlank() ? p.getAntecedents() : "Aucun");
            });
            lblDossierMotif.setText(c.getMotifConsultation() != null && !c.getMotifConsultation().isBlank()
                    ? c.getMotifConsultation() : "—");
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur chargement dossier : " + e.getMessage());
        }
    }

    /** Pré-remplit le formulaire avec les données déjà saisies (consultation rouverte). */
    private void preRemplirActes(Consultation c) {
        txtTaille.setText(nz(c.getTaille()));
        txtPoids.setText(nz(c.getPoids()));
        txtTemp.setText(nz(c.getTemperature()));
        txtTension.setText(nz(c.getTension()));
        txtPouls.setText(nz(c.getPouls()));
        txtDiagnostic.setText(nz(c.getDiagnostic()));
        txtPrescription.setText(nz(c.getPrescription()));
        txtActeMedical.setText(nz(c.getActeMedical()));
        dpControle.setValue(c.getDateControle());
    }

    private void chargerTraitements(int idConsultation) {
        try {
            List<Traitement> trts = traitementDao.findByConsultation(idConsultation);
            tableTraitements.setItems(FXCollections.observableArrayList(trts));
            BigDecimal total = traitementDao.totalByConsultation(idConsultation);
            lblTotalTraitements.setText("Total traitements : " + total.toPlainString() + " FCFA");
        } catch (Exception e) {
            lblTotalTraitements.setText("—");
        }
    }

    @FXML
    private void ajouterTraitement() {
        if (consultationCourante == null) {
            alerte(Alert.AlertType.WARNING, "Ouvrez d'abord une consultation.");
            return;
        }
        String libelle = txtTrtLibelle.getText().trim();
        if (libelle.isEmpty()) {
            alerte(Alert.AlertType.WARNING, "Le libellé du traitement est obligatoire.");
            return;
        }
        try {
            Traitement t = new Traitement();
            t.setIdConsultation(consultationCourante.getId());
            t.setLibelle(libelle);
            t.setType(cbTrtType.getValue());
            t.setDosage(txtTrtDosage.getText().trim());
            t.setDuree(txtTrtDuree.getText().trim());
            t.setQuantite(txtTrtQte.getText().isBlank() ? 1 : Integer.parseInt(txtTrtQte.getText().trim()));
            t.setPrixUnitaire(txtTrtPrix.getText().isBlank()
                    ? BigDecimal.ZERO : new BigDecimal(txtTrtPrix.getText().trim()));
            traitementDao.insert(t);
            txtTrtLibelle.clear(); txtTrtDosage.clear();
            txtTrtDuree.clear(); txtTrtQte.clear(); txtTrtPrix.clear();
            chargerTraitements(consultationCourante.getId());
        } catch (NumberFormatException ex) {
            alerte(Alert.AlertType.WARNING, "Quantité ou prix invalide.");
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur ajout traitement : " + e.getMessage());
        }
    }

    @FXML
    private void supprimerTraitement() {
        Traitement sel = tableTraitements.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerte(Alert.AlertType.WARNING, "Sélectionnez un traitement à supprimer.");
            return;
        }
        try {
            traitementDao.delete(sel.getId());
            chargerTraitements(consultationCourante.getId());
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur suppression : " + e.getMessage());
        }
    }

    @FXML
    private void terminerConsultation() {
        if (consultationCourante == null) {
            alerte(Alert.AlertType.WARNING, "Ouvrez d'abord une consultation.");
            return;
        }
        if (txtDiagnostic.getText().isBlank()) {
            alerte(Alert.AlertType.WARNING, "Le diagnostic est obligatoire pour clôturer.");
            return;
        }
        try {
            consultationCourante.setTaille(txtTaille.getText().trim());
            consultationCourante.setPoids(txtPoids.getText().trim());
            consultationCourante.setTemperature(txtTemp.getText().trim());
            consultationCourante.setTension(txtTension.getText().trim());
            consultationCourante.setPouls(txtPouls.getText().trim());
            consultationCourante.setDiagnostic(txtDiagnostic.getText().trim());
            consultationCourante.setPrescription(txtPrescription.getText().trim());
            consultationCourante.setActeMedical(txtActeMedical.getText().trim());
            consultationCourante.setDateControle(dpControle.getValue());
            consultationCourante.setStatut(StatutConsultation.TERMINEE);
            consultationDao.update(consultationCourante);
            alerte(Alert.AlertType.INFORMATION,
                    "Consultation clôturée. Le patient peut se rendre à la caisse.");
            masquerDetail();
            chargerConsultations();
        } catch (Exception e) {
            alerte(Alert.AlertType.ERROR, "Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void fermer() {
        masquerDetail();
    }

    @FXML
    private void retour() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil_medecin.fxml", "Espace médecin");
    }

    // ── Helpers d'affichage ──────────────────────────────────
    private void afficherDetail() {
        paneDetail.setVisible(true);  paneDetail.setManaged(true);
        lblAucun.setVisible(false);   lblAucun.setManaged(false);
    }

    private void masquerDetail() {
        consultationCourante = null;
        paneDetail.setVisible(false); paneDetail.setManaged(false);
        lblAucun.setVisible(true);    lblAucun.setManaged(true);
    }

    private String statutLisible(StatutConsultation s) {
        if (s == null) return "";
        return switch (s) {
            case EN_COURS -> "À consulter";
            case TERMINEE -> "Terminée";
            case ANNULEE  -> "Annulée";
        };
    }

    private String nz(String s) { return s == null ? "" : s; }

    private void alerte(Alert.AlertType type, String msg) {
        new Alert(type, msg, ButtonType.OK).showAndWait();
    }
}
