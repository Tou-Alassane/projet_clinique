# Contrat de Maintenance — MIAGE Health

---

## Parties contractantes

**Prestataire :**  
Équipe de développement — Projet Licence 3 MIAGE 2025-2026  
Université Félix Houphouët-Boigny — UFR Mathématiques et Informatique

**Client :**  
MIAGE Health — Clinique médicale  
Cocody, Abidjan, Côte d'Ivoire

---

## Article 1 — Objet du contrat

Le présent contrat a pour objet de définir les conditions dans lesquelles le prestataire assure la maintenance de l'application **MIAGE Health — Gestion des consultations**, développée dans le cadre du projet de Licence 3 MIAGE 2025-2026.

---

## Article 2 — Description de l'application

| Élément | Détail |
|---|---|
| Nom | MIAGE Health |
| Version | 1.0 |
| Technologie | Java 21 / JavaFX / MySQL 8 |
| Environnement | Application desktop Windows |
| Date de livraison | Juin 2026 |

---

## Article 3 — Types de maintenance

### 3.1 Maintenance corrective

Correction des anomalies et bugs constatés après la mise en production.

**Délais d'intervention selon la criticité :**

| Niveau | Description | Délai de prise en charge | Délai de résolution |
|---|---|---|---|
| **Critique** | Application inutilisable, perte de données | 4 heures | 24 heures |
| **Majeur** | Fonctionnalité principale bloquée | 24 heures | 72 heures |
| **Mineur** | Dysfonctionnement mineur, contournement possible | 48 heures | 1 semaine |

### 3.2 Maintenance évolutive

Ajout de nouvelles fonctionnalités ou amélioration des fonctionnalités existantes, sur demande du client.

Exemples d'évolutions possibles :
- Export PDF des factures
- Envoi de rappels de RDV par SMS
- Module de gestion des stocks médicaux
- Tableau de bord avec graphiques
- Application mobile complémentaire

Chaque évolution fait l'objet d'un **devis séparé**.

### 3.3 Maintenance préventive

- Mise à jour des dépendances (JavaFX, MySQL Connector)
- Optimisation des requêtes SQL
- Sauvegarde et archivage des données
- Vérification de la sécurité

**Fréquence :** trimestrielle

### 3.4 Maintenance adaptative

Adaptation de l'application suite à des changements d'environnement :
- Mise à jour du système d'exploitation
- Migration vers une nouvelle version de MySQL
- Changement de matériel serveur

---

## Article 4 — Limites connues de la version 1.0

Les points suivants sont documentés comme limites de la version actuelle :

1. **Hachage des mots de passe** : utilisation de SHA-256 sans sel. Recommandation : migrer vers BCrypt en version 1.1.
2. **Pas de pool de connexions** : une connexion MySQL est ouverte par opération. Acceptable pour un usage mono-poste, à améliorer pour un usage réseau.
3. **Application mono-poste** : l'application est conçue pour un usage sur un seul poste à la fois. Un usage multi-postes simultanés nécessite une refonte de la couche `SessionManager`.
4. **Pas d'export PDF** : les factures sont consultables à l'écran mais non imprimables directement.
5. **Numéro de dossier** : la génération est basée sur le MAX(id) en base, ce qui peut créer des doublons en cas d'insertions simultanées rapides (risque très faible en mono-poste).

---

## Article 5 — Exclusions

Le présent contrat ne couvre pas :
- Les dommages causés par une mauvaise utilisation de l'application
- Les pertes de données dues à une défaillance matérielle non couverte par une sauvegarde
- Les modifications apportées par des tiers non autorisés
- La maintenance de l'infrastructure (serveur, réseau, matériel)

---

## Article 6 — Obligations du client

Le client s'engage à :
- Effectuer des **sauvegardes régulières** de la base de données MySQL
- Signaler tout incident dans les meilleurs délais
- Fournir un accès à l'environnement de production pour les interventions
- Ne pas modifier le code source sans accord préalable du prestataire

**Commande de sauvegarde recommandée (à planifier quotidiennement) :**
```cmd
mysqldump -u root -p miage_health > backup_miage_health_%date%.sql
```

---

## Article 7 — Durée du contrat

Le contrat prend effet à la date de livraison de l'application et est valable pour une durée de **12 mois**, renouvelable par accord mutuel.

---

## Article 8 — Confidentialité

Les données médicales traitées par l'application sont confidentielles. Le prestataire s'engage à ne pas divulguer les informations auxquelles il pourrait avoir accès lors des interventions de maintenance.

---

## Signatures

| | Prestataire | Client |
|---|---|---|
| **Nom** | | |
| **Fonction** | Développeur | Responsable MIAGE Health |
| **Date** | | |
| **Signature** | | |

---

*Contrat établi dans le cadre du projet Licence 3 MIAGE 2025-2026 — Université Félix Houphouët-Boigny*
