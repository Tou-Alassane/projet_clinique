# Manuel d'Utilisation — MIAGE Health
## Gestion des consultations dans une clinique

**Version :** 1.0  
**Projet :** Licence 3 MIAGE — 2025-2026  
**Application :** MIAGE Health

---

## Table des matières

1. [Présentation de l'application](#1-présentation)
2. [Connexion et inscription](#2-connexion-et-inscription)
3. [Page d'accueil — Tableau de bord](#3-page-daccueil)
4. [Gestion des patients](#4-gestion-des-patients)
5. [Gestion des rendez-vous](#5-gestion-des-rendez-vous)
6. [Gestion des consultations](#6-gestion-des-consultations)
7. [Gestion des interventions](#7-gestion-des-interventions)
8. [Facturation](#8-facturation)
9. [Statistiques](#9-statistiques)
10. [Journal des opérations (Traces)](#10-journal-des-opérations)
11. [Espace patient](#11-espace-patient)
12. [Comptes et rôles](#12-comptes-et-rôles)

---

## 1. Présentation

MIAGE Health est une application de bureau (JavaFX) permettant la gestion complète des consultations médicales de la clinique MIAGE Health (Cocody, Abidjan).

**Fonctionnalités principales :**
- Gestion des patients et de leurs dossiers
- Planification et suivi des rendez-vous
- Enregistrement et suivi des consultations médicales
- Gestion des examens complémentaires
- Planification des interventions en salle spécialisée
- Facturation et prise en charge assurance
- Tableau de bord statistique en temps réel
- Journal d'audit de toutes les opérations
- Espace patient en ligne (dossier, RDV, consultations, factures)

---

## 2. Connexion et inscription

### 2.1 Se connecter

Au lancement de l'application, l'écran de connexion s'affiche.

1. Saisir votre **identifiant** (login)
2. Saisir votre **mot de passe**
3. Cliquer sur **"Se connecter"**

En cas d'erreur, un message s'affiche en rouge sous le formulaire.

> **Compte administrateur par défaut :**  
> Login : `admin` | Mot de passe : `admin`

### 2.2 S'inscrire (personnel de la clinique)

Cliquer sur **"S'inscrire"** depuis l'écran de connexion.

- Remplir : identifiant, mot de passe (min. 4 caractères), nom, prénom
- Choisir un rôle : Secrétaire, Médecin, Infirmier(ère), Comptable
- Si le rôle est **Médecin** : renseigner la spécialité et le grade
- Cliquer sur **"Créer le compte"**

> Le rôle ADMIN ne peut pas être créé via ce formulaire.

### 2.3 S'inscrire (patient)

Cliquer sur **"Espace patient"** depuis l'écran de connexion.

- Saisir votre **numéro de dossier** (fourni à l'accueil de la clinique, ex : `DOS-2026-001`)
- Choisir un identifiant et un mot de passe
- Cliquer sur **"Créer mon compte"**

> Le dossier patient doit avoir été créé préalablement par le secrétariat.

### 2.4 Se déconnecter

Cliquer sur le bouton **"Déconnexion"** en bas de la page d'accueil.

---

## 3. Page d'accueil

Après connexion, la page d'accueil s'adapte automatiquement à votre rôle.

### Pour le personnel (Admin, Secrétaire, Médecin, etc.)

Le menu affiche uniquement les modules auxquels vous avez accès.

**Tableau de bord (Admin, Secrétaire, Comptable) :**
- **Médecins disponibles** : nombre de médecins actifs
- **RDV en attente** : rendez-vous non encore confirmés
- **Consultations du jour** : consultations enregistrées aujourd'hui
- **Recettes du jour** : montant total des paiements reçus aujourd'hui

### Pour le patient

L'espace patient affiche 4 boutons :
- Mon dossier
- Mes rendez-vous
- Mes consultations
- Mes factures

---

## 4. Gestion des patients

**Accès :** Admin, Secrétaire, Médecin, Infirmier

### Créer un nouveau patient

1. Aller dans **"Patients"**
2. Remplir le formulaire : nom, prénom, date de naissance, sexe, téléphone, adresse, assurance
3. Le numéro de dossier est généré automatiquement (ex : `DOS-2026-004`)
4. Cliquer sur **"Enregistrer"**

### Modifier un patient

1. Sélectionner le patient dans la liste
2. Modifier les champs souhaités dans le formulaire
3. Cliquer sur **"Modifier"**

---

## 5. Gestion des rendez-vous

**Accès :** Admin, Secrétaire, Médecin

### Planifier un rendez-vous

1. Aller dans **"Rendez-vous"**
2. Sélectionner le **patient** et le **médecin**
3. Choisir la **date** (calendrier) et l'**heure** (format HH:mm, ex : `09:30`)
4. Saisir le **motif** de la consultation
5. Cocher **"Urgence"** si nécessaire
6. Cliquer sur **"Planifier"**

Le rendez-vous apparaît dans la liste avec le statut **EN_ATTENTE**.

### Confirmer un rendez-vous

1. Sélectionner le rendez-vous dans la liste
2. Cliquer sur **"Confirmer"**

Le statut passe à **CONFIRME**.

> **Astuce :** Depuis la page Consultations, le bouton "Planifier contrôle" crée automatiquement un RDV de suivi pour le même patient et médecin.

---

## 6. Gestion des consultations

**Accès :** Admin, Secrétaire, Médecin, Infirmier (lecture)

### Créer une consultation

1. Aller dans **"Consultations"**
2. Sélectionner le **patient** et le **médecin**
3. Choisir le **type** : PREMIERE, SUIVI ou URGENCE
4. Saisir le **diagnostic** et les **observations** (optionnel à la création)
5. Cocher **"En observation"** si le patient est mis en observation
6. Cliquer sur **"Créer"**

La consultation est créée avec le statut **EN_COURS**.

### Terminer une consultation

1. Sélectionner la consultation dans la liste
2. Compléter le **diagnostic** et les **observations**
3. Cliquer sur **"Terminer"**

Le statut passe à **TERMINEE**.

### Ajouter un examen complémentaire

1. Sélectionner une consultation dans la liste
2. Dans la section **"Examens"**, choisir la **prestation** (ex : Analyse sanguine, Radiographie)
3. Saisir le **résultat** de l'examen
4. Cliquer sur **"Ajouter examen"**

---

## 7. Gestion des interventions

**Accès :** Admin, Secrétaire, Médecin (création) | Infirmier (lecture)

### Planifier une intervention

1. Aller dans **"Interventions"**
2. Sélectionner le **patient**, la **salle** et le **médecin** (optionnel)
3. Choisir la **date et heure**
4. Saisir le **type** d'intervention (ex : Chirurgie mineure) et une **description**
5. Cliquer sur **"Planifier"**

**Salles disponibles :**
- Salle Consultation A
- Salle Accouchement
- Bloc Chirurgie
- Laboratoire
- Radiologie
- Urgences
- Unité Observation

### Changer le statut d'une intervention

Sélectionner l'intervention et utiliser les boutons **"Démarrer"** ou **"Terminer"**.

---

## 8. Facturation

**Accès :** Admin, Secrétaire, Comptable

### Émettre une facture

1. Aller dans **"Facturation"**
2. Sélectionner la **consultation** à facturer
3. Sélectionner la **prestation** correspondante
4. Cliquer sur **"Émettre facture"**

Un numéro de facture est généré automatiquement (ex : `FACT-2026-0001`).

**Tarifs des prestations :**
| Prestation | Prix (FCFA) |
|---|---|
| Consultation générale | 15 000 |
| Consultation spécialisée | 25 000 |
| Analyse sanguine | 12 000 |
| Radiographie | 18 000 |
| Échographie | 22 000 |
| Chirurgie mineure | 85 000 |
| Hospitalisation courte | 35 000 |

### Enregistrer un paiement

1. Sélectionner la facture dans la liste
2. Saisir le **montant payé** par le patient
3. Saisir le **montant pris en charge par l'assurance**
4. Cliquer sur **"Enregistrer paiement"**

**Statuts de facture :**
- **EMISE** : facture créée, non payée
- **PARTIELLE** : paiement partiel enregistré
- **PAYEE** : facture entièrement réglée
- **ANNULEE** : facture annulée

---

## 9. Statistiques

**Accès :** Admin, Secrétaire, Comptable

Aller dans **"Statistiques"** pour voir :
- Nombre de médecins disponibles
- RDV en attente
- Consultations du jour
- Total des patients
- Interventions planifiées
- Recettes du jour (FCFA)

Cliquer sur **"Actualiser"** pour mettre à jour les données en temps réel.

---

## 10. Journal des opérations

**Accès :** Admin uniquement

Aller dans **"Journal d'audit"** pour consulter toutes les opérations enregistrées :
- Date et heure de l'opération
- Utilisateur concerné
- Type d'action (CONNEXION, CREATION_PATIENT, EMISSION_FACTURE, etc.)
- Détails de l'opération

---

## 11. Espace patient

Après connexion avec un compte patient, l'espace personnel donne accès à :

### Mon dossier
Affiche les informations personnelles : nom, prénom, date de naissance, téléphone, adresse, assurance, numéro de dossier.

### Mes rendez-vous
Liste de tous vos rendez-vous avec la date, le médecin, le motif et le statut.

### Mes consultations
Historique de toutes vos consultations avec le diagnostic et les observations.

### Mes factures
Liste de vos factures avec les montants, la prise en charge assurance et le statut de paiement.

---

## 12. Comptes et rôles

| Rôle | Modules accessibles |
|---|---|
| **Admin** | Tout (patients, RDV, consultations, interventions, facturation, statistiques, traces) |
| **Secrétaire** | Patients, RDV, consultations, interventions, facturation |
| **Médecin** | Patients, RDV, consultations, interventions |
| **Infirmier** | Patients, consultations (lecture), interventions (lecture) |
| **Comptable** | Facturation, statistiques |
| **Patient** | Mon dossier, mes RDV, mes consultations, mes factures |

---

*Document rédigé dans le cadre du projet Licence 3 MIAGE 2025-2026 — MIAGE Health*
