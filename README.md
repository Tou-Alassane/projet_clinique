# MIAGE Health — Gestion des consultations

Application JavaFX + MySQL pour la clinique **MIAGE Health** (projet Licence 3 MIAGE 2025-2026).

## Deux acteurs

L'application repose sur **deux profils** connectés (voir cahier des charges) :

- **Administrateur / secrétaire** : enregistre les patients, crée les comptes médecins,
  planifie les rendez-vous, ouvre les consultations (attribution d'un médecin),
  encaisse à la caisse et reçoit les notifications de reports de rendez-vous.
- **Médecin** : consulte ses rendez-vous du jour et à venir, reporte un rendez-vous
  (l'administrateur est alors notifié), ouvre le dossier de son patient, saisit les
  constantes, le diagnostic et **tous les traitements**, puis clôture la consultation.

## Parcours métier

1. La secrétaire enregistre le patient (dossier généré automatiquement) et lui attribue
   un médecin en ouvrant une consultation.
2. Le médecin retrouve la consultation dans son espace, remplit le dossier
   (constantes vitales, diagnostic, prescription) et saisit les traitements réalisés.
3. Il clôture la consultation : le patient est envoyé à la caisse.
4. À la caisse, la facture est calculée à partir des traitements + frais de consultation,
   **puis le pourcentage de prise en charge des assurances du patient est déduit** ;
   le patient règle le reste à payer.
5. Si un médecin reporte un rendez-vous, l'administrateur voit la notification sur son
   tableau de bord et rappelle les patients concernés pour les informer de la nouvelle date.

## Fonctionnalités

- Connexion sécurisée (Administrateur et Médecin, mots de passe SHA-256)
- Tableaux de bord dédiés + notifications de reports de RDV
- Gestion des patients, création de comptes médecins
- Rendez-vous (urgence ou planifiés) et reports
- Consultations médicales + traitements
- Facturation à la caisse avec déduction automatique des assurances (jusqu'à 2 par patient)
- Statistiques (médecins disponibles, RDV en attente, recettes du jour, etc.)
- Traçabilité des opérations (`operation_trace`)

## Prérequis

- JDK 21+
- Maven 3.8+
- MySQL 8+
- IntelliJ IDEA (recommandé)

## Installation base de données

1. Démarrer MySQL
2. Exécuter le script :

```bash
mysql -u root -p < database/schema.sql
```

3. Configurer `src/main/resources/database.properties` :

```properties
db.url=jdbc:mysql://localhost:3306/bdconsultation?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Abidjan
db.user=root
db.password=VOTRE_MOT_DE_PASSE
```

## Connexion et comptes

- **Connexion** : écran de login avec identifiant et mot de passe (Administrateur ou Médecin).
- **Création des médecins** : depuis l'espace administrateur, bouton « Nouveau médecin »
  (nom, prénom, contact, CNI, spécialité, grade, identifiant, mot de passe).
- **Enregistrement des patients** : depuis l'espace administrateur, écran « Patients ».
  Le patient n'a pas de compte : il est pris en charge physiquement par le personnel.

| Login     | Mot de passe | Rôle    |
|-----------|--------------|---------|
| admin     | admin        | Administrateur |
| dr.konan  | 1234         | Médecin |
| dr.diallo | 1234         | Médecin |

## Lancement

```bash
cd Projet_clinique
mvn clean javafx:run
```

Ou depuis IntelliJ : exécuter la classe `Launcher`.

## Structure du projet

```
src/main/java/.../model/      Entités métier
src/main/java/.../dao/        Accès JDBC MySQL
src/main/java/.../service/    Logique métier
src/main/java/.../controller/ Contrôleurs JavaFX
src/main/resources/fxml/      Interfaces Scene Builder
database/schema.sql           Schéma et données initiales
```

## Livrables attendus (hors code)

- Liste des 2 développeurs
- Manuel d'utilisation / d'installation
- Contrat de maintenance
- Dossier d'analyse UML
