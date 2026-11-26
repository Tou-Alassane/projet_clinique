# Manuel d'Installation — MIAGE Health

**Version :** 1.0  
**Projet :** Licence 3 MIAGE — 2025-2026

---

## Prérequis

| Logiciel | Version minimale | Lien |
|---|---|---|
| Java JDK | 21 | https://adoptium.net |
| Maven | 3.8 | https://maven.apache.org |
| MySQL | 8.0 | https://dev.mysql.com |
| IntelliJ IDEA | 2023+ (recommandé) | https://www.jetbrains.com |

---

## Étape 1 — Installer Java JDK 21

1. Télécharger **Eclipse Temurin JDK 21** sur https://adoptium.net
2. Lancer l'installateur et suivre les étapes
3. Vérifier l'installation :
   ```
   java -version
   ```
   Résultat attendu : `openjdk version "21.x.x"`

---

## Étape 2 — Installer MySQL 8

1. Télécharger MySQL Installer sur https://dev.mysql.com/downloads/installer/
2. Choisir **MySQL Server** + **MySQL Workbench** (optionnel)
3. Lors de la configuration :
   - Choisir un mot de passe pour l'utilisateur `root`
   - Conserver le port par défaut : **3306**
4. Vérifier que le service MySQL est démarré

---

## Étape 3 — Créer la base de données

Ouvrir un terminal (cmd) et exécuter :

```cmd
mysql -u root -p < database\schema.sql
```

Saisir le mot de passe root quand demandé.

Cela crée :
- La base de données `miage_health`
- Toutes les tables (patient, utilisateur, medecin, consultation, etc.)
- Le compte administrateur (`admin` / `admin`)
- Les salles et prestations de base
- 3 patients de démonstration

**Vérification :**
```sql
mysql -u root -p
USE miage_health;
SHOW TABLES;
```

---

## Étape 4 — Configurer la connexion

Ouvrir le fichier :
```
src/main/resources/database.properties
```

Modifier selon votre configuration MySQL :

```properties
db.url=jdbc:mysql://localhost:3306/miage_health?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Abidjan
db.user=root
db.password=VOTRE_MOT_DE_PASSE_ROOT
```

> Si MySQL est sur un autre port, remplacer `3306` par le bon port.

---

## Étape 5 — Lancer l'application

### Option A — Via Maven (ligne de commande)

```cmd
cd Projet_clinique
mvnw.cmd clean javafx:run
```

### Option B — Via IntelliJ IDEA

1. Ouvrir IntelliJ IDEA
2. **File > Open** → sélectionner le dossier `Projet_clinique`
3. Attendre que Maven télécharge les dépendances
4. Ouvrir `src/main/java/.../Launcher.java`
5. Cliquer sur le bouton **▶ Run**

---

## Étape 6 — Première connexion

Au lancement, l'écran de connexion s'affiche.

| Champ | Valeur |
|---|---|
| Identifiant | `admin` |
| Mot de passe | `admin` |

> **Important :** Changer le mot de passe administrateur après la première connexion.

---

## Résolution des problèmes courants

### "Erreur base de données" à la connexion
- Vérifier que le service MySQL est démarré
- Vérifier le mot de passe dans `database.properties`
- Vérifier que la base `miage_health` existe : `SHOW DATABASES;`

### "JavaFX runtime components are missing"
- Vérifier que le JDK 21 est bien sélectionné dans IntelliJ (File > Project Structure > SDK)
- Utiliser `mvnw.cmd clean javafx:run` plutôt que de lancer directement le `.jar`

### La fenêtre ne s'affiche pas
- Vérifier que la résolution d'écran est au moins 1000×650 (taille minimale de la fenêtre)

---

## Désinstallation

1. Supprimer le dossier du projet
2. Supprimer la base de données (optionnel) :
   ```sql
   DROP DATABASE miage_health;
   ```

---

*Document rédigé dans le cadre du projet Licence 3 MIAGE 2025-2026 — MIAGE Health*
