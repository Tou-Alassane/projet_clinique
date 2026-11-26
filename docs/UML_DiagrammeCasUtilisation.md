# Diagramme des Cas d'Utilisation — MIAGE Health

## Acteurs

| Acteur       | Description                                              |
|--------------|----------------------------------------------------------|
| Admin        | Gère les comptes, voit tout, accède aux traces           |
| Secrétaire   | Gère patients, RDV, consultations, facturation           |
| Médecin      | Gère ses consultations, RDV, patients                    |
| Infirmier    | Consulte patients, consultations, interventions          |
| Comptable    | Gère la facturation et les statistiques financières      |
| Patient      | Consulte son dossier, ses RDV, consultations, factures   |

---

## Cas d'utilisation par acteur

### Authentification (tous les acteurs)
```
[Utilisateur] --> (Se connecter)
[Utilisateur] --> (Se déconnecter)
[Nouveau personnel] --> (S'inscrire comme personnel)
[Nouveau patient] --> (S'inscrire comme patient)
```

### Gestion des Patients
```
[Admin] --> (Créer un patient)
[Admin] --> (Modifier un patient)
[Admin] --> (Consulter la liste des patients)
[Secrétaire] --> (Créer un patient)
[Secrétaire] --> (Modifier un patient)
[Secrétaire] --> (Consulter la liste des patients)
[Médecin] --> (Consulter la liste des patients)
[Infirmier] --> (Consulter la liste des patients)
```

### Gestion des Rendez-vous
```
[Admin] --> (Planifier un RDV)
[Admin] --> (Confirmer un RDV)
[Admin] --> (Annuler un RDV)
[Secrétaire] --> (Planifier un RDV)
[Secrétaire] --> (Confirmer un RDV)
[Médecin] --> (Consulter ses RDV)
[Patient] --> (Consulter ses RDV)
```

### Gestion des Consultations
```
[Admin] --> (Créer une consultation)
[Admin] --> (Terminer une consultation)
[Secrétaire] --> (Créer une consultation)
[Médecin] --> (Créer une consultation)
[Médecin] --> (Terminer une consultation)
[Médecin] --> (Ajouter un examen)
[Médecin] --> (Planifier un contrôle)
[Infirmier] --> (Consulter les consultations)
[Patient] --> (Consulter ses consultations)
```

### Gestion des Interventions
```
[Admin] --> (Planifier une intervention)
[Admin] --> (Modifier le statut d'une intervention)
[Secrétaire] --> (Planifier une intervention)
[Médecin] --> (Planifier une intervention)
[Infirmier] --> (Consulter les interventions)
```

### Facturation
```
[Admin] --> (Émettre une facture)
[Admin] --> (Enregistrer un paiement)
[Secrétaire] --> (Émettre une facture)
[Secrétaire] --> (Enregistrer un paiement)
[Comptable] --> (Émettre une facture)
[Comptable] --> (Enregistrer un paiement)
[Patient] --> (Consulter ses factures)
```

### Statistiques
```
[Admin] --> (Voir le tableau de bord)
[Secrétaire] --> (Voir le tableau de bord)
[Comptable] --> (Voir les statistiques financières)
```

### Traçabilité
```
[Admin] --> (Consulter le journal des opérations)
```

---

## Représentation textuelle PlantUML

```plantuml
@startuml MIAGE_Health_UseCases

left to right direction
skinparam packageStyle rectangle

actor Admin
actor Secrétaire
actor Médecin
actor Infirmier
actor Comptable
actor Patient

rectangle "MIAGE Health" {

  package "Authentification" {
    usecase "Se connecter" as UC_LOGIN
    usecase "Se déconnecter" as UC_LOGOUT
    usecase "S'inscrire (personnel)" as UC_INSCR
    usecase "S'inscrire (patient)" as UC_INSCR_PAT
  }

  package "Patients" {
    usecase "Créer un patient" as UC_CREATE_PAT
    usecase "Modifier un patient" as UC_EDIT_PAT
    usecase "Lister les patients" as UC_LIST_PAT
  }

  package "Rendez-vous" {
    usecase "Planifier un RDV" as UC_RDV
    usecase "Confirmer un RDV" as UC_CONFIRM_RDV
    usecase "Mes rendez-vous" as UC_MES_RDV
  }

  package "Consultations" {
    usecase "Créer une consultation" as UC_CONSULT
    usecase "Terminer une consultation" as UC_END_CONSULT
    usecase "Ajouter un examen" as UC_EXAMEN
    usecase "Planifier un contrôle" as UC_CONTROLE
    usecase "Mes consultations" as UC_MES_CONSULT
  }

  package "Interventions" {
    usecase "Planifier une intervention" as UC_INTERV
    usecase "Voir les interventions" as UC_LIST_INTERV
  }

  package "Facturation" {
    usecase "Émettre une facture" as UC_FACTURE
    usecase "Enregistrer un paiement" as UC_PAIEMENT
    usecase "Mes factures" as UC_MES_FACT
  }

  package "Statistiques & Traces" {
    usecase "Tableau de bord" as UC_STATS
    usecase "Journal des opérations" as UC_TRACES
  }
}

' Authentification
Admin --> UC_LOGIN
Secrétaire --> UC_LOGIN
Médecin --> UC_LOGIN
Infirmier --> UC_LOGIN
Comptable --> UC_LOGIN
Patient --> UC_LOGIN

' Patients
Admin --> UC_CREATE_PAT
Admin --> UC_EDIT_PAT
Admin --> UC_LIST_PAT
Secrétaire --> UC_CREATE_PAT
Secrétaire --> UC_EDIT_PAT
Secrétaire --> UC_LIST_PAT
Médecin --> UC_LIST_PAT
Infirmier --> UC_LIST_PAT

' RDV
Admin --> UC_RDV
Admin --> UC_CONFIRM_RDV
Secrétaire --> UC_RDV
Secrétaire --> UC_CONFIRM_RDV
Médecin --> UC_RDV
Patient --> UC_MES_RDV

' Consultations
Admin --> UC_CONSULT
Admin --> UC_END_CONSULT
Secrétaire --> UC_CONSULT
Médecin --> UC_CONSULT
Médecin --> UC_END_CONSULT
Médecin --> UC_EXAMEN
Médecin --> UC_CONTROLE
Infirmier --> UC_CONSULT
Patient --> UC_MES_CONSULT

' Interventions
Admin --> UC_INTERV
Secrétaire --> UC_INTERV
Médecin --> UC_INTERV
Infirmier --> UC_LIST_INTERV

' Facturation
Admin --> UC_FACTURE
Admin --> UC_PAIEMENT
Secrétaire --> UC_FACTURE
Secrétaire --> UC_PAIEMENT
Comptable --> UC_FACTURE
Comptable --> UC_PAIEMENT
Patient --> UC_MES_FACT

' Stats & Traces
Admin --> UC_STATS
Admin --> UC_TRACES
Secrétaire --> UC_STATS
Comptable --> UC_STATS

@enduml
```

---

## Diagramme de Classes simplifié

```plantuml
@startuml MIAGE_Health_Classes

class Utilisateur {
  - id : int
  - login : String
  - motDePasse : String
  - nom : String
  - prenom : String
  - role : Role
  - idPatient : Integer
  - actif : boolean
  + getNomComplet() : String
}

class Patient {
  - id : int
  - numeroDossier : String
  - nom : String
  - prenom : String
  - dateNaissance : LocalDate
  - sexe : String
  - telephone : String
  - adresse : String
  - assurance : String
  + getNomComplet() : String
}

class Medecin {
  - id : int
  - idUtilisateur : int
  - specialite : String
  - grade : String
  - disponible : boolean
}

class RendezVous {
  - id : int
  - idPatient : int
  - idMedecin : int
  - dateHeure : LocalDateTime
  - motif : String
  - urgence : boolean
  - statut : StatutRdv
}

class Consultation {
  - id : int
  - idPatient : int
  - idMedecin : int
  - idRdv : Integer
  - dateConsultation : LocalDateTime
  - typeConsultation : TypeConsultation
  - diagnostic : String
  - observations : String
  - enObservation : boolean
  - statut : StatutConsultation
}

class Examen {
  - id : int
  - idConsultation : int
  - idPrestation : int
  - resultat : String
  - dateExamen : LocalDateTime
}

class Facture {
  - id : int
  - idConsultation : int
  - numeroFacture : String
  - montantTotal : BigDecimal
  - montantAssurance : BigDecimal
  - montantPaye : BigDecimal
  - statut : StatutFacture
  + getResteAPayer() : BigDecimal
}

class LigneFacture {
  - id : int
  - idFacture : int
  - libelle : String
  - quantite : int
  - prixUnitaire : BigDecimal
}

class Intervention {
  - id : int
  - idPatient : int
  - idSalle : int
  - idMedecin : Integer
  - dateIntervention : LocalDateTime
  - typeIntervention : String
  - statut : StatutIntervention
}

class Salle {
  - id : int
  - nom : String
  - typeSalle : String
  - capacite : int
  - disponible : boolean
}

class Prestation {
  - id : int
  - libelle : String
  - prix : BigDecimal
  - categorie : String
}

class OperationTrace {
  - id : int
  - idUtilisateur : Integer
  - action : String
  - details : String
  - dateOperation : LocalDateTime
}

enum Role {
  ADMIN
  SECRETAIRE
  MEDECIN
  INFIRMIER
  COMPTABLE
  PATIENT
}

enum StatutRdv {
  EN_ATTENTE
  CONFIRME
  TERMINE
  ANNULE
}

enum StatutConsultation {
  EN_COURS
  TERMINEE
  ANNULEE
}

enum StatutFacture {
  EMISE
  PARTIELLE
  PAYEE
  ANNULEE
}

Utilisateur "1" -- "0..1" Patient : est lié à
Utilisateur "1" -- "0..1" Medecin : est
Utilisateur --> Role

Patient "1" -- "0..*" RendezVous : a
Medecin "1" -- "0..*" RendezVous : reçoit
RendezVous "0..1" -- "0..1" Consultation : génère

Patient "1" -- "0..*" Consultation : subit
Medecin "1" -- "0..*" Consultation : réalise
Consultation "1" -- "0..*" Examen : comprend
Consultation "1" -- "0..1" Facture : facturée par
Facture "1" -- "1..*" LigneFacture : contient

Patient "1" -- "0..*" Intervention : subit
Salle "1" -- "0..*" Intervention : accueille
Medecin "0..1" -- "0..*" Intervention : pratique

Examen --> Prestation
RendezVous --> StatutRdv
Consultation --> StatutConsultation
Facture --> StatutFacture

@enduml
```

---

## Diagramme de Séquence — Connexion et navigation

```plantuml
@startuml Sequence_Connexion

actor Utilisateur
participant "LoginController" as LC
participant "AuthService" as AS
participant "UtilisateurDao" as UD
participant "PasswordUtil" as PU
participant "SessionManager" as SM
participant "TraceDao" as TD
database "MySQL" as DB

Utilisateur -> LC : saisit login + mot de passe
LC -> AS : authentifier(login, mdp)
AS -> UD : findByLogin(login)
UD -> DB : SELECT * FROM utilisateur WHERE login=?
DB --> UD : ResultSet
UD --> AS : Optional<Utilisateur>

alt Utilisateur trouvé
  AS -> PU : verify(mdp, hash)
  PU --> AS : true/false

  alt Mot de passe correct
    AS -> SM : connecter(utilisateur)
    AS -> TD : enregistrer(id, "CONNEXION", ...)
    TD -> DB : INSERT INTO operation_trace
    AS --> LC : Optional<Utilisateur> (présent)
    LC -> LC : changerScene("accueil.fxml")
  else Mot de passe incorrect
    AS --> LC : Optional.empty()
    LC -> Utilisateur : affiche "Identifiant ou mot de passe incorrect"
  end
else Utilisateur non trouvé
  AS --> LC : Optional.empty()
  LC -> Utilisateur : affiche "Identifiant ou mot de passe incorrect"
end

@enduml
```

---

## Diagramme de Séquence — Créer une consultation

```plantuml
@startuml Sequence_Consultation

actor Secrétaire
participant "ConsultationsController" as CC
participant "ConsultationService" as CS
participant "ConsultationDao" as CD
participant "TraceDao" as TD
database "MySQL" as DB

Secrétaire -> CC : sélectionne patient + médecin + type
Secrétaire -> CC : clique "Créer"
CC -> CS : creer(consultation)
CS -> CD : insert(consultation)
CD -> DB : INSERT INTO consultation (...)
DB --> CD : id généré
CD --> CS : id
CS -> TD : enregistrer(userId, "CREATION_CONSULTATION", ...)
TD -> DB : INSERT INTO operation_trace
CS --> CC : id consultation
CC -> CC : charger() — rafraîchit la table
CC -> Secrétaire : affiche "Consultation créée"

@enduml
```
