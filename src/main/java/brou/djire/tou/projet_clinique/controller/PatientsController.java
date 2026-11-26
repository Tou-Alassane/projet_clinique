package brou.djire.tou.projet_clinique.controller;

import brou.djire.tou.projet_clinique.dao.AssuranceDao;
import brou.djire.tou.projet_clinique.dao.PatientDao;
import brou.djire.tou.projet_clinique.model.Assurance;
import brou.djire.tou.projet_clinique.model.Patient;
import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.SessionManager;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Fiche patient : création (secrétaire) et modification (double-clic depuis la liste).
 * Le numéro de dossier est généré automatiquement à la création.
 */
public class PatientsController {

    /** Patient à charger en mode modification (positionné par la liste avant navigation). */
    private static Patient patientAEditer;
    public static void editer(Patient p) { patientAEditer = p; }

    @FXML private Label lblUtilisateur, lblTitreFiche, lblSucces, lblErreur;

    @FXML private TextField txtDossier, txtNom, txtPrenom, txtLieu, txtCni,
                            txtTel, txtEmail, txtProfession, txtGroupe, txtAdresse;
    @FXML private TextArea  txtAntecedents;
    @FXML private ComboBox<Integer> cbJour, cbAnnee;
    @FXML private ComboBox<String>  cbMois, cbSexe;

    // Assurance (facultatif — jusqu'à 2)
    @FXML private ComboBox<Assurance> cbAssurance1, cbAssurance2;
    @FXML private TextField txtPolice1, txtPolice2;

    private static final List<String> MOIS = List.of(
            "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
            "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre");

    private final PatientDao    patientDao   = new PatientDao();
    private final AssuranceDao  assuranceDao = new AssuranceDao();

    private Patient patientCourant;   // null = création ; sinon = modification
    private boolean modeEdition;

    @FXML
    private void initialize() {
        cbSexe.setItems(FXCollections.observableArrayList("M", "F"));
        // Date de naissance : sélection uniquement (jour / mois / année), jamais dans le futur
        for (int j = 1; j <= 31; j++) cbJour.getItems().add(j);
        cbMois.setItems(FXCollections.observableArrayList(MOIS));
        for (int a = LocalDate.now().getYear(); a >= 1900; a--) cbAnnee.getItems().add(a);

        lblUtilisateur.setText(SessionManager.getNomConnecte() + " — " + SessionManager.getRoleConnecte());
        chargerAssurances();
        masquerMessages();

        // Mode modification si un patient a été sélectionné dans la liste
        if (patientAEditer != null) {
            patientCourant = patientAEditer;
            patientAEditer = null;
            modeEdition = true;
            lblTitreFiche.setText("Modifier le dossier " + nz(patientCourant.getNumeroDossier()));
            remplirFormulaire(patientCourant);
            prefillAssurances(patientCourant.getId());
        }
    }

    /** Construit la date de naissance à partir des 3 listes ; null si non renseignée. */
    private LocalDate lireDateNaissance() {
        Integer jour = cbJour.getValue();
        String  mois = cbMois.getValue();
        Integer annee = cbAnnee.getValue();
        if (jour == null && mois == null && annee == null) return null;
        if (jour == null || mois == null || annee == null) {
            throw new IllegalArgumentException("Date de naissance incomplète : indiquez le jour, le mois et l'année.");
        }
        LocalDate date;
        try {
            date = LocalDate.of(annee, MOIS.indexOf(mois) + 1, jour);
        } catch (java.time.DateTimeException e) {
            throw new IllegalArgumentException("Date de naissance invalide (ex : le 31 février n'existe pas).");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date de naissance doit être dans le passé.");
        }
        return date;
    }

    private void chargerAssurances() {
        javafx.util.StringConverter<Assurance> conv = new javafx.util.StringConverter<>() {
            @Override public String toString(Assurance a) {
                return a == null ? "" : a.getNom() + " ("
                        + a.getTauxPriseEnCharge().stripTrailingZeros().toPlainString() + "%)";
            }
            @Override public Assurance fromString(String s) { return null; }
        };
        cbAssurance1.setConverter(conv);
        cbAssurance2.setConverter(conv);
        try {
            List<Assurance> liste = assuranceDao.findAll();
            cbAssurance1.setItems(FXCollections.observableArrayList(liste));
            cbAssurance2.setItems(FXCollections.observableArrayList(liste));
        } catch (Exception e) {
            erreur("Impossible de charger la liste des assurances : " + e.getMessage());
        }
    }

    private void remplirFormulaire(Patient p) {
        txtDossier.setText(nz(p.getNumeroDossier()));
        txtNom.setText(nz(p.getNom()));
        txtPrenom.setText(nz(p.getPrenom()));
        txtLieu.setText(nz(p.getLieuNaissance()));
        cbSexe.setValue(p.getSexe());
        txtCni.setText(nz(p.getCni()));
        txtTel.setText(nz(p.getTelephone()));
        txtEmail.setText(nz(p.getEmail()));
        txtProfession.setText(nz(p.getProfession()));
        txtGroupe.setText(nz(p.getGroupeSanguin()));
        txtAntecedents.setText(nz(p.getAntecedents()));
        txtAdresse.setText(nz(p.getAdresse()));
        if (p.getDateNaissance() != null) {
            LocalDate d = p.getDateNaissance();
            cbJour.setValue(d.getDayOfMonth());
            cbMois.setValue(MOIS.get(d.getMonthValue() - 1));
            cbAnnee.setValue(d.getYear());
        }
    }

    private void prefillAssurances(int idPatient) {
        try {
            List<Assurance> liens = assuranceDao.findByPatient(idPatient);
            if (!liens.isEmpty()) {
                cbAssurance1.setValue(trouverAssurance(liens.get(0).getId()));
                txtPolice1.setText(nz(liens.get(0).getNumeroPolice()));
            }
            if (liens.size() >= 2) {
                cbAssurance2.setValue(trouverAssurance(liens.get(1).getId()));
                txtPolice2.setText(nz(liens.get(1).getNumeroPolice()));
            }
        } catch (Exception e) {
            erreur("Impossible de charger les assurances du patient : " + e.getMessage());
        }
    }

    private Assurance trouverAssurance(int idAssurance) {
        for (Assurance a : cbAssurance1.getItems()) {
            if (a.getId() == idAssurance) return a;
        }
        return null;
    }

    @FXML
    private void nouveau() {
        masquerMessages();
        patientCourant = null;
        modeEdition = false;
        lblTitreFiche.setText("Fiche patient");
        viderFormulaire();
    }

    @FXML
    private void enregistrer() {
        masquerMessages();
        if (txtNom.getText().isBlank() || txtPrenom.getText().isBlank()) {
            erreur("Le nom et le prénom sont obligatoires.");
            return;
        }
        try {
            boolean creation = (patientCourant == null);
            Patient p = creation ? new Patient() : patientCourant;
            p.setNom(txtNom.getText().trim());
            p.setPrenom(txtPrenom.getText().trim());
            p.setDateNaissance(lireDateNaissance());
            p.setLieuNaissance(txtLieu.getText().trim());
            p.setSexe(cbSexe.getValue());
            p.setCni(txtCni.getText().trim());
            p.setTelephone(txtTel.getText().trim());
            p.setEmail(txtEmail.getText().trim());
            p.setProfession(txtProfession.getText().trim());
            p.setGroupeSanguin(txtGroupe.getText().trim());
            p.setAntecedents(txtAntecedents.getText().trim());
            p.setAdresse(txtAdresse.getText().trim());

            int idPatient;
            if (creation) {
                p.setNumeroDossier(patientDao.genererNumeroDossier());
                idPatient = patientDao.insert(p);
            } else {
                patientDao.update(p);
                idPatient = p.getId();
                assuranceDao.deleteLinksForPatient(idPatient); // remplacement des assurances
            }

            // Rattachement des assurances (facultatif, max 2, sans doublon)
            String detailAssurance = "";
            Assurance a1 = cbAssurance1.getValue();
            Assurance a2 = cbAssurance2.getValue();
            if (a1 != null) {
                assuranceDao.linkPatient(idPatient, a1.getId(), txtPolice1.getText());
                detailAssurance = " — assurance : " + a1.getNom();
            }
            if (a2 != null && (a1 == null || a2.getId() != a1.getId())) {
                assuranceDao.linkPatient(idPatient, a2.getId(), txtPolice2.getText());
                detailAssurance += (a1 == null ? " — assurance : " : " + ") + a2.getNom();
            }
            if (a1 == null && a2 == null) {
                detailAssurance = " — patient non assuré";
            }

            if (creation) {
                viderFormulaire();
                succes("✓  Patient « " + p.getNomComplet() + " » créé avec succès — N° dossier "
                        + p.getNumeroDossier() + detailAssurance);
            } else {
                succes("✓  Dossier de « " + p.getNomComplet() + " » (N° " + p.getNumeroDossier()
                        + ") mis à jour" + detailAssurance);
            }
        } catch (IllegalArgumentException iae) {
            erreur(iae.getMessage());
        } catch (Exception e) {
            erreur("Erreur lors de l'enregistrement : " + e.getMessage());
        }
    }

    @FXML
    private void retour() throws Exception {
        if (modeEdition)
            NavigationUtil.changerScene(StageHolder.get(), "liste_patients.fxml", "Patients enregistrés");
        else if (SessionManager.estAdmin())
            NavigationUtil.changerScene(StageHolder.get(), "accueil_admin.fxml", "Administration — MIAGE Health");
        else
            NavigationUtil.changerScene(StageHolder.get(), "accueil_medecin.fxml", "Espace médecin — MIAGE Health");
    }

    @FXML
    private void deconnecter() throws Exception {
        SessionManager.deconnecter();
        NavigationUtil.changerScene(StageHolder.get(), "login.fxml", "MIAGE Health — Connexion");
    }

    private void viderFormulaire() {
        txtDossier.clear(); txtNom.clear(); txtPrenom.clear();
        txtLieu.clear(); txtCni.clear(); txtTel.clear(); txtEmail.clear();
        txtProfession.clear(); txtGroupe.clear(); txtAdresse.clear();
        txtAntecedents.clear();
        cbJour.getSelectionModel().clearSelection();
        cbMois.getSelectionModel().clearSelection();
        cbAnnee.getSelectionModel().clearSelection();
        cbSexe.getSelectionModel().clearSelection();
        cbAssurance1.getSelectionModel().clearSelection();
        cbAssurance2.getSelectionModel().clearSelection();
        txtPolice1.clear(); txtPolice2.clear();
    }

    private void succes(String msg) {
        lblSucces.setText(msg);
        lblSucces.setVisible(true); lblSucces.setManaged(true);
    }

    private void erreur(String msg) {
        lblErreur.setText(msg);
        lblErreur.setVisible(true); lblErreur.setManaged(true);
    }

    private void masquerMessages() {
        lblSucces.setVisible(false); lblSucces.setManaged(false);
        lblErreur.setVisible(false); lblErreur.setManaged(false);
    }

    private String nz(String s) { return s == null ? "" : s; }
}
