package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.AssuranceDao;
import brou.djire.tou.projet_clinique.dao.ConsultationDao;
import brou.djire.tou.projet_clinique.dao.FactureDao;
import brou.djire.tou.projet_clinique.dao.PatientDao;
import brou.djire.tou.projet_clinique.dao.TraitementDao;
import brou.djire.tou.projet_clinique.model.*;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class FacturesController {

    @FXML private TableView<Facture> tableFactures;
    @FXML private TableColumn<Facture, String> colNum, colPatient, colTotal, colPatientDoit, colPaye, colStatut;

    // Émission facture
    @FXML private ComboBox<Consultation> cbConsultation;
    @FXML private Label lblMontantSoins, lblMontantConsult, lblTotalBrut;
    @FXML private Label lblAssurance1, lblMontantAss1, lblAssurance2, lblMontantAss2;
    @FXML private Label lblPatientDoit;

    // Paiement
    @FXML private TextField txtMontantPaye;
    @FXML private Label lblResteApayer;

    private final FactureDao    factureDao    = new FactureDao();
    private final ConsultationDao consDao     = new ConsultationDao();
    private final TraitementDao traitementDao = new TraitementDao();
    private final PatientDao    patientDao    = new PatientDao();
    private final AssuranceDao  assuranceDao  = new AssuranceDao();
    private final NumberFormat  nf = NumberFormat.getInstance(Locale.FRANCE);
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private BigDecimal montantPatientCourant = BigDecimal.ZERO;
    private int idConsultationCourant = 0;

    @FXML
    private void initialize() {
        setupTable();
        charger();
        cbConsultation.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Consultation c) {
                return c == null ? "" : "#" + c.getId() + " — " + c.getNomPatient() +
                        " (" + (c.getDateConsultation() != null ? c.getDateConsultation().format(fmt) : "") + ")";
            }
            @Override public Consultation fromString(String s) { return null; }
        });
        cbConsultation.setOnAction(e -> calculerFacture());
    }

    private void setupTable() {
        tableFactures.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colNum.setCellValueFactory(new PropertyValueFactory<>("numeroFacture"));
        colPatient.setCellValueFactory(new PropertyValueFactory<>("nomPatient"));
        colTotal.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                nf.format(c.getValue().getMontantTotal())));
        colPatientDoit.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                nf.format(c.getValue().getMontantPatient())));
        colPaye.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                nf.format(c.getValue().getMontantPaye())));
        colStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getStatut() != null ? c.getValue().getStatut().name() : ""));

        tableFactures.getSelectionModel().selectedItemProperty().addListener((o, a, f) -> {
            if (f != null) {
                BigDecimal reste = f.getResteAPayer();
                lblResteApayer.setText("Reste à payer : " + nf.format(reste) + " FCFA");
            }
        });
    }

    private void charger() {
        try {
            tableFactures.setItems(FXCollections.observableArrayList(factureDao.findAll()));
            // Ne montrer que les consultations TERMINEE non encore facturées
            List<Consultation> aFacturer = new java.util.ArrayList<>();
            for (Consultation c : consDao.findAll()) {
                if (c.getStatut() == StatutConsultation.TERMINEE
                        && factureDao.findByConsultation(c.getId()).isEmpty()) {
                    aFacturer.add(c);
                }
            }
            cbConsultation.setItems(FXCollections.observableArrayList(aFacturer));
        } catch (Exception e) {
            alerte("Erreur chargement : " + e.getMessage());
        }
    }

    private void calculerFacture() {
        Consultation c = cbConsultation.getValue();
        if (c == null) return;
        idConsultationCourant = c.getId();
        try {
            // Montant soins = somme des traitements
            BigDecimal soins = traitementDao.totalByConsultation(c.getId());
            // Montant consultation fixe = 15 000 FCFA (ajustable)
            BigDecimal consultation = new BigDecimal("15000");
            BigDecimal total = soins.add(consultation);

            lblMontantSoins.setText(nf.format(soins) + " FCFA");
            lblMontantConsult.setText(nf.format(consultation) + " FCFA");
            lblTotalBrut.setText(nf.format(total) + " FCFA");

            // Récupérer les assurances du patient
            List<Assurance> assurances = assuranceDao.findByPatient(c.getIdPatient());
            BigDecimal montantAss1 = BigDecimal.ZERO;
            BigDecimal montantAss2 = BigDecimal.ZERO;
            BigDecimal taux1 = BigDecimal.ZERO;
            BigDecimal taux2 = BigDecimal.ZERO;

            if (assurances.size() >= 1) {
                taux1 = assurances.get(0).getTauxPriseEnCharge();
                montantAss1 = total.multiply(taux1).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                lblAssurance1.setText(assurances.get(0).getNom() + " (" + taux1.toPlainString() + "%)");
                lblMontantAss1.setText("— " + nf.format(montantAss1) + " FCFA");
            } else {
                lblAssurance1.setText("Aucune assurance");
                lblMontantAss1.setText("0 FCFA");
            }
            if (assurances.size() >= 2) {
                taux2 = assurances.get(1).getTauxPriseEnCharge();
                montantAss2 = total.multiply(taux2).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                lblAssurance2.setText(assurances.get(1).getNom() + " (" + taux2.toPlainString() + "%)");
                lblMontantAss2.setText("— " + nf.format(montantAss2) + " FCFA");
            } else {
                lblAssurance2.setText("Pas de 2ème assurance");
                lblMontantAss2.setText("0 FCFA");
            }

            montantPatientCourant = total.subtract(montantAss1).subtract(montantAss2);
            if (montantPatientCourant.compareTo(BigDecimal.ZERO) < 0)
                montantPatientCourant = BigDecimal.ZERO;
            lblPatientDoit.setText("👉 Patient doit payer : " + nf.format(montantPatientCourant) + " FCFA");

        } catch (Exception e) {
            alerte("Erreur calcul : " + e.getMessage());
        }
    }

    @FXML
    private void emettre() {
        Consultation c = cbConsultation.getValue();
        if (c == null) { alerte("Sélectionnez une consultation."); return; }
        try {
            if (factureDao.findByConsultation(c.getId()).isPresent()) {
                alerte("Une facture existe déjà pour cette consultation.");
                charger();
                return;
            }
            BigDecimal soins = traitementDao.totalByConsultation(c.getId());
            BigDecimal consultation = new BigDecimal("15000");
            BigDecimal total = soins.add(consultation);
            List<Assurance> assurances = assuranceDao.findByPatient(c.getIdPatient());

            Facture f = new Facture();
            f.setIdConsultation(c.getId());
            f.setNumeroFacture(factureDao.genererNumero());
            f.setMontantSoins(soins);
            f.setMontantConsultation(consultation);
            f.setMontantTotal(total);

            BigDecimal taux1 = BigDecimal.ZERO, mont1 = BigDecimal.ZERO;
            BigDecimal taux2 = BigDecimal.ZERO, mont2 = BigDecimal.ZERO;
            if (assurances.size() >= 1) {
                taux1 = assurances.get(0).getTauxPriseEnCharge();
                mont1 = total.multiply(taux1).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
            if (assurances.size() >= 2) {
                taux2 = assurances.get(1).getTauxPriseEnCharge();
                mont2 = total.multiply(taux2).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
            f.setTauxAssurance1(taux1); f.setMontantAssurance1(mont1);
            f.setTauxAssurance2(taux2); f.setMontantAssurance2(mont2);
            BigDecimal patientDoit = total.subtract(mont1).subtract(mont2);
            if (patientDoit.compareTo(BigDecimal.ZERO) < 0) patientDoit = BigDecimal.ZERO;
            f.setMontantPatient(patientDoit);
            f.setMontantPaye(BigDecimal.ZERO);
            f.setStatut(StatutFacture.EMISE);

            factureDao.insert(f);
            charger();
            alerte("Facture émise. Patient doit payer : " + nf.format(patientDoit) + " FCFA");
        } catch (Exception e) {
            alerte("Erreur émission : " + e.getMessage());
        }
    }

    @FXML
    private void enregistrerPaiement() {
        Facture sel = tableFactures.getSelectionModel().getSelectedItem();
        if (sel == null) { alerte("Sélectionnez une facture."); return; }
        if (txtMontantPaye.getText().isBlank()) { alerte("Saisissez le montant payé."); return; }
        try {
            BigDecimal paye = new BigDecimal(txtMontantPaye.getText().trim().replace(" ", ""));
            BigDecimal totalPaye = sel.getMontantPaye().add(paye);
            StatutFacture statut = totalPaye.compareTo(sel.getMontantPatient()) >= 0
                    ? StatutFacture.PAYEE : StatutFacture.PARTIELLE;
            factureDao.updatePaiement(sel.getId(), totalPaye, statut);
            txtMontantPaye.clear();
            charger();
            alerte("Paiement enregistré. Statut : " + statut.name());
        } catch (NumberFormatException ex) {
            alerte("Montant invalide.");
        } catch (Exception e) {
            alerte("Erreur paiement : " + e.getMessage());
        }
    }

    @FXML
    private void retour() throws Exception {
        NavigationUtil.changerScene(StageHolder.get(), "accueil_admin.fxml", "Administration");
    }

    private void alerte(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}
